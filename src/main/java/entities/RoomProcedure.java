package entities;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;

@Entity(tableName = "RoomProcedure")
public class RoomProcedure {
	@Id
    @GeneratedValue
    @Column(name = "room_id", nullable = false)
    private Integer roomId;

    @Column(name = "room_number", nullable = false, unique = true)
    private String roomNumber;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    @Override
    public String toString() {
        return "RoomProcedure [ID=" + roomId +
               ", Number=" + roomNumber +
               ", Capacity=" + capacity + "]";
    }
}
