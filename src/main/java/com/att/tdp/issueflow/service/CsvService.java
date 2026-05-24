package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.ImportSummaryResponse;
import com.att.tdp.issueflow.model.Priority;
import com.att.tdp.issueflow.model.Project;
import com.att.tdp.issueflow.model.Status;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketType;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.ProjectRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CsvService {

    private final TicketRepository ticketRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    // Defines the columns for the CSV
    private static final String[] HEADERS = {"id", "title", "description", "status", "priority", "type", "assigneeId"};

    public ByteArrayInputStream exportTickets(Long projectId) {
        List<Ticket> tickets = ticketRepository.findByProjectId(projectId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVPrinter csvPrinter = new CSVPrinter(new PrintWriter(out), CSVFormat.DEFAULT.builder().setHeader(HEADERS).build())) {

            for (Ticket ticket : tickets) {
                csvPrinter.printRecord(
                        ticket.getId(),
                        ticket.getTitle(),
                        ticket.getDescription(),
                        ticket.getStatus().name(),
                        ticket.getPriority().name(),
                        ticket.getType().name(),
                        ticket.getAssignee() != null ? ticket.getAssignee().getId() : ""
                );
            }

            csvPrinter.flush();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Failed to export data to CSV: " + e.getMessage());
        }
    }

    public ImportSummaryResponse importTickets(Long projectId, MultipartFile file) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

        int createdCount = 0;
        int failedCount = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(fileReader,
                     CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build())) {

            Iterable<CSVRecord> csvRecords = csvParser.getRecords();

            for (CSVRecord csvRecord : csvRecords) {
                try {
                    // Extract fields
                    String title = csvRecord.get("title");
                    String description = csvRecord.get("description");
                    Status status = Status.valueOf(csvRecord.get("status").toUpperCase());
                    Priority priority = Priority.valueOf(csvRecord.get("priority").toUpperCase());
                    TicketType type = TicketType.valueOf(csvRecord.get("type").toUpperCase());

                    String assigneeIdStr = csvRecord.isSet("assigneeId") ? csvRecord.get("assigneeId") : "";
                    User assignee = null;

                    if (!assigneeIdStr.isEmpty()) {
                        assignee = userRepository.findById(Long.parseLong(assigneeIdStr))
                                .orElseThrow(() -> new IllegalArgumentException("Assignee ID " + assigneeIdStr + " not found"));
                    }

                    // Build and save ticket
                    Ticket ticket = Ticket.builder()
                            .title(title)
                            .description(description)
                            .status(status)
                            .priority(priority)
                            .type(type)
                            .project(project)
                            .assignee(assignee)
                            .build();

                    ticketRepository.save(ticket);
                    createdCount++;

                } catch (Exception e) {
                    failedCount++;
                    errors.add("Row " + csvRecord.getRecordNumber() + " failed: " + e.getMessage());
                }
            }

            return ImportSummaryResponse.builder()
                    .created(createdCount)
                    .failed(failedCount)
                    .errors(errors)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse CSV file: " + e.getMessage());
        }
    }
}