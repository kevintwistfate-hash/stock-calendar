package com.example.stockcalendar.dto;

import com.example.stockcalendar.entity.OperationType;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class StockMemoDTO {

    private Long id;

    @NotNull(message = "日期不能为空")
    private LocalDate memoDate;

    @Size(max = 16, message = "股票代码长度不能超过16")
    private String stockCode;

    @NotBlank(message = "股票名称不能为空")
    @Size(max = 64, message = "股票名称长度不能超过64")
    private String stockName;

    @NotNull(message = "操作类型不能为空")
    private OperationType operationType;

    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    @DecimalMin(value = "0.001", message = "价格必须大于0")
    private BigDecimal price;

    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getMemoDate() { return memoDate; }
    public void setMemoDate(LocalDate memoDate) { this.memoDate = memoDate; }
    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }
    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }
    public OperationType getOperationType() { return operationType; }
    public void setOperationType(OperationType operationType) { this.operationType = operationType; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
