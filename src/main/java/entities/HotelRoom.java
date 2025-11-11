package entities;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;

@Entity(tableName = "HotelRoom")
public class HotelRoom {
	@Id
    @GeneratedValue
    @Column(name = "hotelroom_id", nullable = false)
    private Integer hotelRoomId;

    @Column(name = "room_number", nullable = false, unique = true)
    private String roomNumber;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    public Integer getHotelRoomId() {
        return hotelRoomId;
    }

    public void setHotelRoomId(Integer hotelRoomId) {
        this.hotelRoomId = hotelRoomId;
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
        return "HotelRoom [ID=" + hotelRoomId +
               ", Number=" + roomNumber +
               ", Capacity=" + capacity + "]";
    }
}
