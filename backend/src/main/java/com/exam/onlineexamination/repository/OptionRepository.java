package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.Option;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptionRepository extends JpaRepository<Option, Long> {

}
