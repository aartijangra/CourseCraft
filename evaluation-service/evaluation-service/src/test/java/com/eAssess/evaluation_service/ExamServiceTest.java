package com.eAssess.evaluation_service;

import com.eAssess.evaluation_service.Model.Response;
import com.eAssess.evaluation_service.Model.Exam;
import com.eAssess.evaluation_service.Model.QuestionWrapper;
import com.eAssess.evaluation_service.Repository.ExamDao;
import com.eAssess.evaluation_service.Service.ExamService;
import com.eAssess.evaluation_service.feign.ExamInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ExamServiceTest {

    @Mock
    private ExamDao examDao;

    @Mock
    private ExamInterface examInterface;

    @InjectMocks
    private ExamService examService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testCreateExam_Success() {
        String category = "Java";
        int numQ = 5;
        String title = "Java Basics Exam";
        List<Integer> questions = Arrays.asList(1, 2, 3, 4, 5);

        when(examInterface.getProblemsForExam(category, numQ)).thenReturn(new ResponseEntity<>(questions, HttpStatus.OK));
        when(examDao.save(any(Exam.class))).thenReturn(new Exam());

        ResponseEntity<String> response = examService.createExam(category, numQ, title);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody());
        verify(examInterface, times(1)).getProblemsForExam(category, numQ);
        verify(examDao, times(1)).save(any(Exam.class));
    }

    @Test
    void testCreateExam_NullResponseFromExamInterface() {
        String category = "Java";
        int numQ = 5;
        String title = "Java Basics Exam";

        when(examInterface.getProblemsForExam(category, numQ)).thenReturn(new ResponseEntity<>(null, HttpStatus.OK));
        when(examDao.save(any(Exam.class))).thenReturn(new Exam());

        ResponseEntity<String> response = examService.createExam(category, numQ, title);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody());
        verify(examInterface, times(1)).getProblemsForExam(category, numQ);
        verify(examDao, times(1)).save(any(Exam.class));
    }

    @Test
    void testCreateExam_EmptyQuestionList() {
        String category = "Java";
        int numQ = 5;
        String title = "Java Basics Exam";
        List<Integer> questions = new ArrayList<>();

        when(examInterface.getProblemsForExam(category, numQ)).thenReturn(new ResponseEntity<>(questions, HttpStatus.OK));
        when(examDao.save(any(Exam.class))).thenReturn(new Exam());

        ResponseEntity<String> response = examService.createExam(category, numQ, title);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody());
        verify(examInterface, times(1)).getProblemsForExam(category, numQ);
        verify(examDao, times(1)).save(any(Exam.class));
    }

    @Test
    void testCreateExam_ExceptionFromExamInterface() {
        String category = "Java";
        int numQ = 5;
        String title = "Java Basics Exam";

        when(examInterface.getProblemsForExam(category, numQ)).thenThrow(new RuntimeException("Service unavailable"));

        assertThrows(RuntimeException.class, () -> {
            examService.createExam(category, numQ, title);
        });
        verify(examInterface, times(1)).getProblemsForExam(category, numQ);
        verify(examDao, never()).save(any(Exam.class));
    }

    @Test
    void testCreateExam_ExceptionDuringSave() {
        String category = "Java";
        int numQ = 5;
        String title = "Java Basics Exam";
        List<Integer> questions = Arrays.asList(1, 2, 3, 4, 5);

        when(examInterface.getProblemsForExam(category, numQ)).thenReturn(new ResponseEntity<>(questions, HttpStatus.OK));
        when(examDao.save(any(Exam.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            examService.createExam(category, numQ, title);
        });
        verify(examInterface, times(1)).getProblemsForExam(category, numQ);
        verify(examDao, times(1)).save(any(Exam.class));
    }

    @Test
    void testCalculateResult_Success() {
        Integer examId = 1;
        List<Response> responses = Arrays.asList(new Response(), new Response());
        Integer expectedScore = 5;

        when(examInterface.getScore(responses)).thenReturn(new ResponseEntity<>(expectedScore, HttpStatus.OK));

        ResponseEntity<Integer> response = examService.calculateResult(examId, responses);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedScore, response.getBody());
        verify(examInterface, times(1)).getScore(responses);
    }

    @Test
    void testCalculateResult_NullResponses() {

        Integer examId = 1;
        List<Response> responses = null;
        Integer expectedScore = 0;

        when(examInterface.getScore(null)).thenReturn(new ResponseEntity<>(expectedScore, HttpStatus.OK));

        ResponseEntity<Integer> response = examService.calculateResult(examId, responses);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedScore, response.getBody());
        verify(examInterface, times(1)).getScore(null);
    }

    @Test
    void testCalculateResult_EmptyResponses() {

        Integer examId = 1;
        List<Response> responses = new ArrayList<>();
        Integer expectedScore = 0;

        when(examInterface.getScore(responses)).thenReturn(new ResponseEntity<>(expectedScore, HttpStatus.OK));

        ResponseEntity<Integer> response = examService.calculateResult(examId, responses);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedScore, response.getBody());
        verify(examInterface, times(1)).getScore(responses);
    }

    @Test
    void testCalculateResult_ExceptionFromExamInterface() {
        Integer examId = 1;
        List<Response> responses = Arrays.asList(new Response(), new Response());

        when(examInterface.getScore(responses)).thenThrow(new RuntimeException("Scoring service error"));


        assertThrows(RuntimeException.class, () -> {
            examService.calculateResult(examId, responses);
        });
        verify(examInterface, times(1)).getScore(responses);
    }

    @Test
    void testCalculateResult_ErrorResponse() {
        // Arrange
        Integer examId = 1;
        List<Response> responses = Arrays.asList(new Response(), new Response());

        when(examInterface.getScore(responses)).thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

        // Act
        ResponseEntity<Integer> response = examService.calculateResult(examId, responses);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(examInterface, times(1)).getScore(responses);
    }
}