package com.eAssess.evaluation_service.controller;

import com.eAssess.evaluation_service.Model.ExamDTO;
import com.eAssess.evaluation_service.Model.QuestionWrapper;

import com.eAssess.evaluation_service.Model.Response;

import com.eAssess.evaluation_service.Service.ExamService;
import com.eAssess.evaluation_service.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("exam")
public class ExamController {
	
	@Autowired
	ExamService examService;

	@Autowired
	private JwtUtil jwtUtil;

	@PostMapping("create")
	public ResponseEntity<String> createExam(@RequestBody ExamDTO ExamDTO){
		return examService.createExam(ExamDTO.getCategory(), ExamDTO.getNumQ(), ExamDTO.getTitle());
	}

	@PostMapping("getExam/{examId}")
	public ResponseEntity<?> getExamQuestions(@PathVariable Integer examId,@RequestHeader("Authorization") String authHeader) {
		String token = authHeader.substring(7); // remove "Bearer "
		String userId = jwtUtil.extractUsername(token);
		boolean isAdmin = jwtUtil.isAdmin(token);

		return examService.getExamQuestions(examId, userId, isAdmin,authHeader);
	}

	@PostMapping("submitExam/{id}")
	public ResponseEntity<Integer> submitExam(@PathVariable Integer id, @RequestBody List<Response> responses){
		ResponseEntity<Integer> result = examService.calculateResult(id, responses);

		Integer score = result.getBody();
		if (score != null && isFullScore(id, score)) {
			notifyCertificateService(id, responses);
		}

		return result;
	}

	private boolean isFullScore(Integer examId, Integer score) {
		// Get the total number of questions in the exam
		Integer totalQuestions = examService.getExamQuestionCount(examId);
		return totalQuestions != null && score.equals(totalQuestions);
	}

	private void notifyCertificateService(Integer examId, List<Response> responses) {
	}

	@GetMapping("ExamId/{examId}")
	String getExamById(@PathVariable("examId") String examId){
		return examService.getExamById(examId);
	}

	@GetMapping("examTitle/{examId}/title")
	String getExamTitleById(@PathVariable("examId") String examId){
		return examService.getExamTitleById(examId);
	}
	
}
