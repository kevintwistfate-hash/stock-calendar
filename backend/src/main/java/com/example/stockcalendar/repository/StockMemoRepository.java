package com.example.stockcalendar.repository;

import com.example.stockcalendar.entity.StockMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockMemoRepository extends JpaRepository<StockMemo, Long> {

    List<StockMemo> findByMemoDateBetweenOrderByMemoDateAscIdDesc(LocalDate start, LocalDate end);

    List<StockMemo> findByMemoDateOrderByIdDesc(LocalDate memoDate);
}
