package entities;

import java.util.Date;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;
import utils.DateUtils;

@Entity(tableName = "Client")
public class Client {
	@Id
	@GeneratedValue
	@Column(name = "client_id", nullable = false)
	private Integer clientId;
	
	@Column(name = "full_name", nullable = false)
	private String fullName;
	
	@Column(name = "birth_date")
    private Date birthDate;

    @Column(name = "phone", nullable = false, unique = true)
    private String phone;

    @Column(name = "email", unique = true)
    private String email;
    
    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    @Override
    public String toString() {
        return "Client [ID=" + clientId +
               ", Name=" + fullName +
               ", Birth=" + (birthDate != null ? DateUtils.formatDate(birthDate) : "null") +
               ", Phone=" + phone +
               ", Email=" + email + "]";
    }
}
