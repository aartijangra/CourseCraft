package com.eAssess.problem_service.Service;

import com.eAssess.problem_service.Model.Problem;
import com.eAssess.problem_service.Model.ProblemPacket;
import com.eAssess.problem_service.Model.Response;
import com.eAssess.problem_service.Repository.ProblemRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProblemServiceTest {

    @Mock
    private ProblemRepo problemRepo;

    @InjectMocks
    private ProblemService problemService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Positive Test Cases

    @Test
    void testGetAllProblems_Success() {
        // Arrange
        Problem p1 = new Problem();
        p1.setId(1);
        p1.setTitle("Binary Search");
        p1.setCategory("Array");

        Problem p2 = new Problem();
        p2.setId(2);
        p2.setTitle("Quick Sort");
        p2.setCategory("Sorting");

        List<Problem> problems = Arrays.asList(p1, p2);
        when(problemRepo.findAll()).thenReturn(problems);

        // Act
        ResponseEntity<List<Problem>> response = problemService.getAllProblems();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("Binary Search", response.getBody().get(0).getTitle());
        assertEquals("Quick Sort", response.getBody().get(1).getTitle());
        verify(problemRepo, times(1)).findAll();
    }

    @Test
    void testGetAllProblems_EmptyList() {
        // Arrange
        when(problemRepo.findAll()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<List<Problem>> response = problemService.getAllProblems();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(problemRepo, times(1)).findAll();
    }

    @Test
    void testGetProblemsByCategory_Success() {
        // Arrange
        Problem p1 = new Problem();
        p1.setCategory("Array");
        p1.setTitle("Two Sum");

        when(problemRepo.findByCategory("Array")).thenReturn(Arrays.asList(p1));

        // Act
        ResponseEntity<List<Problem>> response = problemService.getProblemsByCategory("Array");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("Array", response.getBody().get(0).getCategory());
        assertEquals("Two Sum", response.getBody().get(0).getTitle());
        verify(problemRepo, times(1)).findByCategory("Array");
    }

    @Test
    void testAddProblem_Success() {
        // Arrange
        Problem problem = new Problem();
        problem.setTitle("New Problem");

        when(problemRepo.save(problem)).thenReturn(problem);

        // Act
        ResponseEntity<String> response = problemService.addProblem(problem);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Success", response.getBody());
        verify(problemRepo, times(1)).save(problem);
    }

    @Test
    void testGetProblemsForExam_Success() {
        // Arrange
        List<Integer> problemIds = Arrays.asList(1, 2, 3);
        when(problemRepo.findRandomProblemsByCategory("Array", 3)).thenReturn(problemIds);

        // Act
        ResponseEntity<List<Integer>> response = problemService.getProblemsForExam("Array", 3);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().size());
        assertEquals(Arrays.asList(1, 2, 3), response.getBody());
        verify(problemRepo, times(1)).findRandomProblemsByCategory("Array", 3);
    }

    @Test
    void testGetProblemsFromId_Success() {
        // Arrange
        Problem p1 = new Problem();
        p1.setId(1);
        p1.setTitle("Problem 1");
        p1.setOption1("A");
        p1.setOption2("B");
        p1.setOption3("C");
        p1.setOption4("D");

        when(problemRepo.findById(1)).thenReturn(Optional.of(p1));

        // Act
        ResponseEntity<List<ProblemPacket>> response = problemService.getProblemsFromId(Arrays.asList(1));

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        ProblemPacket packet = response.getBody().get(0);
        assertEquals(1, packet.getId());
        assertEquals("Problem 1", packet.getTitle());
        assertEquals("A", packet.getOption1());
        verify(problemRepo, times(1)).findById(1);
    }

    @Test
    void testGetScore_AllCorrect() {
        // Arrange
        Problem p1 = new Problem();
        p1.setId(1);
        p1.setAnswer("A");

        Problem p2 = new Problem();
        p2.setId(2);
        p2.setAnswer("B");

        Response r1 = new Response();
        r1.setId(1);
        r1.setResponse("A");

        Response r2 = new Response();
        r2.setId(2);
        r2.setResponse("B");

        when(problemRepo.findById(1)).thenReturn(Optional.of(p1));
        when(problemRepo.findById(2)).thenReturn(Optional.of(p2));

        // Act
        ResponseEntity<Integer> response = problemService.getScore(Arrays.asList(r1, r2));

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody());
        verify(problemRepo, times(1)).findById(1);
        verify(problemRepo, times(1)).findById(2);
    }

    @Test
    void testGetScore_SomeCorrect() {
        // Arrange
        Problem p1 = new Problem();
        p1.setId(1);
        p1.setAnswer("A");

        Problem p2 = new Problem();
        p2.setId(2);
        p2.setAnswer("B");

        Response r1 = new Response();
        r1.setId(1);
        r1.setResponse("A");

        Response r2 = new Response();
        r2.setId(2);
        r2.setResponse("C"); // Wrong answer

        when(problemRepo.findById(1)).thenReturn(Optional.of(p1));
        when(problemRepo.findById(2)).thenReturn(Optional.of(p2));

        // Act
        ResponseEntity<Integer> response = problemService.getScore(Arrays.asList(r1, r2));

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody());
    }

    // Negative Test Cases

    @Test
    void testGetAllProblems_Exception() {
        // Arrange
        when(problemRepo.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<List<Problem>> response = problemService.getAllProblems();

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(problemRepo, times(1)).findAll();
    }

    @Test
    void testGetProblemsByCategory_Exception() {
        // Arrange
        when(problemRepo.findByCategory("NonExistentCategory")).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<List<Problem>> response = problemService.getProblemsByCategory("NonExistentCategory");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(problemRepo, times(1)).findByCategory("NonExistentCategory");
    }

    @Test
    void testAddProblem_Exception() {
        // Arrange
        Problem problem = new Problem();
        when(problemRepo.save(problem)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<String> response = problemService.addProblem(problem);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Failure", response.getBody());
        verify(problemRepo, times(1)).save(problem);
    }

    @Test
    void testGetProblemsForExam_EmptyResult() {
        // Arrange
        when(problemRepo.findRandomProblemsByCategory("NonExistentCategory", 5)).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<List<Integer>> response = problemService.getProblemsForExam("NonExistentCategory", 5);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(problemRepo, times(1)).findRandomProblemsByCategory("NonExistentCategory", 5);
    }

    @Test
    void testGetProblemsFromId_NoProblemFound() {
        // Arrange
        when(problemRepo.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            problemService.getProblemsFromId(Arrays.asList(999));
        });

        verify(problemRepo, times(1)).findById(999);
    }

    @Test
    void testGetScore_NoProblemFound() {
        // Arrange
        Response r1 = new Response();
        r1.setId(999);
        r1.setResponse("A");

        when(problemRepo.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            problemService.getScore(Arrays.asList(r1));
        });

        verify(problemRepo, times(1)).findById(999);
    }

    @Test
    void testGetProblemsFromId_MixedResults() {
        // Arrange
        Problem p1 = new Problem();
        p1.setId(1);
        p1.setTitle("Problem 1");
        p1.setOption1("A");
        p1.setOption2("B");
        p1.setOption3("C");
        p1.setOption4("D");

        when(problemRepo.findById(1)).thenReturn(Optional.of(p1));
        when(problemRepo.findById(2)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            problemService.getProblemsFromId(Arrays.asList(1, 2));
        });

        verify(problemRepo, times(1)).findById(1);
        verify(problemRepo, times(1)).findById(2);
    }
}