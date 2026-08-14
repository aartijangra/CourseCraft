package com.eAssess.certificate_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateRequest {
    private Integer examId;
    private Integer userId;
    private String userName;
    private String examTitle;
    private List<Response> responses;
    private List<Integer> correctAnswers;
}