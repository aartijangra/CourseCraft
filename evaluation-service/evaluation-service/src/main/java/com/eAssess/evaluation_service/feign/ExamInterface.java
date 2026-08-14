package com.eAssess.evaluation_service.feign;

import com.eAssess.evaluation_service.Model.QuestionWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.eAssess.evaluation_service.Model.Response;

import java.util.List;

@FeignClient("PROBLEM-SERVICE")
public interface ExamInterface {
    @GetMapping("problem/generate")
    public ResponseEntity<List<Integer>> getProblemsForExam(@RequestParam String category, @RequestParam Integer numQ);

    @PostMapping("problem/getProblems")
    public ResponseEntity<List<QuestionWrapper>> getProblemsFromId(@RequestBody List<Integer> problemId);

    @PostMapping("problem/getScore")
    public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);

}
