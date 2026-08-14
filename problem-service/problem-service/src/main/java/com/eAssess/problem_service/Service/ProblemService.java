package com.eAssess.problem_service.Service;

import com.eAssess.problem_service.Model.Problem;
import com.eAssess.problem_service.Model.ProblemPacket;
import com.eAssess.problem_service.Model.Response;
import com.eAssess.problem_service.Repository.ProblemRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class ProblemService {
	
	@Autowired
	ProblemRepo problemRepo;

	public ResponseEntity<List<Problem>> getAllProblems() {
		try {
			return new ResponseEntity<>(problemRepo.findAll(),HttpStatus.OK) ;
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(),HttpStatus.BAD_REQUEST) ;
	}

	public ResponseEntity<List<Problem>> getProblemsByCategory(String category) {
		try {
			return new ResponseEntity<>(problemRepo.findByCategory(category),HttpStatus.OK) ;
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(),HttpStatus.BAD_REQUEST) ;
		}

	public ResponseEntity<String> addProblem(Problem problem) {
		// TODO Auto-generated method stub
		try {
			problemRepo.save(problem);
		return new ResponseEntity<>("Success",HttpStatus.CREATED);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>("Failure",HttpStatus.BAD_REQUEST) ;
	}


    public ResponseEntity<List<Integer>> getProblemsForExam(String category, Integer numQ) {
		List<Integer> problems=problemRepo.findRandomProblemsByCategory(category,numQ);
		return new ResponseEntity<>(problems,HttpStatus.OK);
	}

	public ResponseEntity<List<ProblemPacket>> getProblemsFromId(List<Integer> problemId) {
		List<ProblemPacket> wrappers = new ArrayList<>();
		List<Problem> problems = new ArrayList<>();

		for(Integer id : problemId){
			problems.add(problemRepo.findById(id).get());
		}
		for(Problem q : problems){
			ProblemPacket w = new ProblemPacket();
			w.setId(q.getId());
			w.setTitle(q.getTitle());
			w.setOption1(q.getOption1());
			w.setOption2(q.getOption2());
			w.setOption3(q.getOption3());
			w.setOption4(q.getOption4());
			wrappers.add(w);
		}

		return new ResponseEntity<>(wrappers,HttpStatus.OK);
	}

	public ResponseEntity<Integer> getScore(List<Response> responses) {
		int right=0;
		for(Response r:responses) {
			Problem ques = problemRepo.findById(r.getId()).get();
			if(r.getResponse().equals(ques.getAnswer())) {
				right++;
			}
		}
		return new ResponseEntity<>(right,HttpStatus.OK);
	}
}
