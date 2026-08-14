package com.eAssess.problem_service.Repository;

import com.eAssess.problem_service.Model.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProblemRepo extends JpaRepository<Problem, Integer> {
	
	List<Problem>findByCategory(String category);

	@Query(value = "SELECT q.id FROM problem q WHERE q.category =:category ORDER BY RANDOM() LIMIT :numQ", nativeQuery = true)
	List<Integer> findRandomProblemsByCategory(String category, int numQ);




}
