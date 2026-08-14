package com.eAssess.problem_service.controller;

import com.eAssess.problem_service.Model.Problem;
import com.eAssess.problem_service.Model.ProblemPacket;
import com.eAssess.problem_service.Model.Response;
import com.eAssess.problem_service.Service.ProblemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("problem")
public class ProblemController {
	
	@Autowired
	ProblemService problemService;

	@Autowired
	Environment environment;
	
	@GetMapping("allProblems")
	public ResponseEntity<List<Problem>> getAllProblems() {
		return problemService.getAllProblems();
	}
	
	@GetMapping("category/{category}")
	 public ResponseEntity<List<Problem>> getProblemsByCategory(@PathVariable("category") String category){
		return problemService.getProblemsByCategory(category);
	}
	
	@PostMapping("addProblem")
	public ResponseEntity<String> addProblem(@RequestBody Problem problem) {
		return problemService.addProblem(problem) ;
		
	}

	@GetMapping("generate")
	public ResponseEntity<List<Integer>> getProblemsForExam(@RequestParam String category,@RequestParam Integer numQ){
		return problemService.getProblemsForExam(category,numQ);
	}

	@PostMapping("getProblems")
	public ResponseEntity<List<ProblemPacket>> getProblemsFromId(@RequestBody List<Integer> problemId){
		System.out.println(environment.getProperty("local.server.port"));
		return problemService.getProblemsFromId(problemId);
	}

	@PostMapping("getScore")
	public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses){
		return problemService.getScore(responses);
	}
}
