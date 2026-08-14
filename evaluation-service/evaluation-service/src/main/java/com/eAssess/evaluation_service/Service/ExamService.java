package com.eAssess.evaluation_service.Service;

import com.eAssess.evaluation_service.Model.Response;
import com.eAssess.evaluation_service.Model.Exam;
import com.eAssess.evaluation_service.Model.QuestionWrapper;
import com.eAssess.evaluation_service.Repository.ExamDao;
import com.eAssess.evaluation_service.feign.ExamInterface;
import com.eAssess.evaluation_service.feign.PaymentServiceClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExamService {

	@Autowired
	ExamDao examDao;

	@Autowired
	ExamInterface examInterface;

	@Autowired
	PaymentServiceClient paymentServiceClient;

	public ResponseEntity<String> createExam(String category, int numQ, String title) {
		List<Integer> questions = examInterface.getProblemsForExam(category, numQ).getBody();
		Exam exam = new Exam();
		exam.setTitle(title);
		exam.setQuestionId(questions);
		examDao.save(exam);
		return new ResponseEntity<>("Success", HttpStatus.OK);
	}

	public ResponseEntity<List<QuestionWrapper>> getExamQuestions(Integer examId, String userId, boolean isAdmin,String authHeader) {
		Optional<Exam> optionalExam = examDao.findById(examId);
		if (!optionalExam.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		// Admin override: skip payment check
		if (!isAdmin) {
			Boolean isPaid = paymentServiceClient.verifyPayment(String.valueOf(examId), userId,authHeader).getBody();
			System.out.println(isPaid);

			if (isPaid == null || !isPaid) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
		}

		List<Integer> questionIds = optionalExam.get().getQuestionId();
		return examInterface.getProblemsFromId(questionIds);
	}


	public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
		return examInterface.getScore(responses);
	}

	public Integer getExamQuestionCount(Integer examId) {
		Optional<Exam> optionalExam = examDao.findById(examId);
		if (!optionalExam.isPresent()) {
			return null;
		}

		Exam exam = optionalExam.get();
		List<Integer> questionIds = exam.getQuestionId();
		return questionIds != null ? questionIds.size() : 0;
	}

	public String getExamById(String examId) {
		Optional<Exam> optionalExam = examDao.findById(Integer.valueOf(examId));
		if (optionalExam.isPresent()) {
			return String.valueOf(optionalExam.get().getId());
		} else {
			throw new RuntimeException("Exam not found with ID: " + examId);
	}
}

	public String getExamTitleById(String examId) {
		Optional<Exam> optionalExam = examDao.findById(Integer.valueOf(examId));
		if (optionalExam.isPresent()) {
			return optionalExam.get().getTitle();
		} else {
			throw new RuntimeException("Exam not found with ID: " + examId);
		}
	}
	}