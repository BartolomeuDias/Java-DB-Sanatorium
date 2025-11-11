package entities;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;

@Entity(tableName = "Staff")
public class Staff {
	@Id
    @GeneratedValue
    @Column(name = "staff_id", nullable = false)
    private Integer staffId;
	
	@Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "position", nullable = false)
    private String position;

    @Column(name = "phone", unique = true)
    private String phone;
    
    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    @Override
    public String toString() {
        return "Staff [ID=" + staffId +
               ", Name=" + fullName +
               ", Position=" + position +
               ", Phone=" + phone + "]";
    }
}
