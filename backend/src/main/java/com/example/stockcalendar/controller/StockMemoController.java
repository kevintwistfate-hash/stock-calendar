package com.example.stockcalendar.controller;

import com.example.stockcalendar.dto.ApiResponse;
import com.example.stockcalendar.dto.StockMemoDTO;
import com.example.stockcalendar.entity.StockMemo;
import com.example.stockcalendar.repository.StockMemoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/memos")
public class StockMemoController {

    private final StockMemoRepository repository;

    public StockMemoController(StockMemoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ApiResponse<List<StockMemoDTO>> listByMonth(@RequestParam int year, @RequestParam int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<StockMemoDTO> data = repository
                .findByMemoDateBetweenOrderByMemoDateAscIdDesc(start, end)
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ApiResponse.ok(data);
    }

    @GetMapping("/by-date")
    public ApiResponse<List<StockMemoDTO>> listByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<StockMemoDTO> data = repository
                .findByMemoDateOrderByIdDesc(date)
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ApiResponse.ok(data);
    }

    @PostMapping
    public ApiResponse<StockMemoDTO> create(@Valid @RequestBody StockMemoDTO dto) {
        StockMemo entity = new StockMemo();
        BeanUtils.copyProperties(dto, entity, "id");
        StockMemo saved = repository.save(entity);
        return ApiResponse.ok(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ApiResponse<StockMemoDTO> update(@PathVariable Long id, @Valid @RequestBody StockMemoDTO dto) {
        StockMemo entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("备忘记录不存在: id=" + id));
        BeanUtils.copyProperties(dto, entity, "id", "createdAt", "updatedAt");
        StockMemo saved = repository.save(entity);
        return ApiResponse.ok(toDTO(saved));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("备忘记录不存在: id=" + id);
        }
        repository.deleteById(id);
        return ApiResponse.ok();
    }

    private StockMemoDTO toDTO(StockMemo entity) {
        StockMemoDTO dto = new StockMemoDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
