package com.example.wasta.repository;

import com.example.wasta.model.Favor;
import com.example.wasta.model.FavorStatus;
import com.example.wasta.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FavorRepository extends JpaRepository<Favor, Long> {

    List<Favor> findByStatus(FavorStatus status);

    List<Favor> findByPoster(User poster);

    List<Favor> findByHelper(User helper);
}
