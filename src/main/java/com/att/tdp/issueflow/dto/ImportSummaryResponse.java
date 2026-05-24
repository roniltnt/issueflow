package com.att.tdp.issueflow.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ImportSummaryResponse {
    private int created;
    private int failed;
    private List<String> errors;
}