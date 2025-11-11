package entities;

import java.math.BigDecimal;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;

@Entity(tableName = "Procedure")
public class ProcedureEntity {
	@Id
    @GeneratedValue
    @Column(name = "procedure_id", nullable = false)
    private Integer procedureId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "price", nullable = false)
    private BigDecimal price;
    
    public Integer getProcedureId() {
        return procedureId;
    }

    public void setProcedureId(Integer procedureId) {
        this.procedureId = procedureId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    @Override
    public String toString() {
        return "Procedure [ID=" + procedureId +
               ", Name=" + name +
               ", Duration=" + duration +
               ", Price=" + price + "]";
    }
}
