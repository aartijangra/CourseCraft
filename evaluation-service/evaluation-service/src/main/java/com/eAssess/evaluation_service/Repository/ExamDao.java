package com.eAssess.evaluation_service.Repository;

import com.eAssess.evaluation_service.Model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ExamDao extends JpaRepository<Exam, Integer>{

}
