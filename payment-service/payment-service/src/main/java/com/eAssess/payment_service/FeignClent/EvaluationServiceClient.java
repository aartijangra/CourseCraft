package com.eAssess.payment_service.FeignClent;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "EVALUATION-SERVICE")
public interface EvaluationServiceClient {

    @GetMapping("/exam/ExamId/{examId}")
    String getExamById(@PathVariable("examId") String examId);

    @GetMapping("/exam/examTitle/{examId}/title")
    String getExamTitleById(@PathVariable("examId") String examId);

}