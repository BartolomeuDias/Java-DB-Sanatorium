package entities;

import java.sql.Date;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;
import annotations.ManyToOne;
import utils.DateUtils;

@Entity(tableName = "Booking")
public class Booking {
	@Id
    @GeneratedValue
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

	@Column(name = "client_id", nullable = false)
	private Integer clientId;

    @Column(name = "hotelroom_id", nullable = false)
    private Integer hotelRoomId;
    
    @ManyToOne(columnName = "hotelroom_id")
    private HotelRoom hotelRoom;
    
	@ManyToOne(columnName = "client_id")
	private Client client;
	
    @Column(name = "date_in", nullable = false)
    private Date dateIn;

    @Column(name = "date_out", nullable = false)
    private Date dateOut;

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getClientId() { return clientId; }
    public void setClientId(Integer clientId) { this.clientId = clientId; }

    public Integer getHotelRoomId() { return hotelRoomId; }
    public void setHotelRoomId(Integer hotelRoomId) { this.hotelRoomId = hotelRoomId; }

    public Client getClient() { return client; }
    public void setClient(Client client) {
        this.client = client;
        this.clientId = (client != null) ? client.getClientId() : null;
    }

    public HotelRoom getHotelRoom() { return hotelRoom; }
    public void setHotelRoom(HotelRoom hotelRoom) {
        this.hotelRoom = hotelRoom;
        this.hotelRoomId = (hotelRoom != null) ? hotelRoom.getHotelRoomId() : null;
    }

    public Date getDateIn() {
        return dateIn;
    }

    public void setDateIn(Date dateIn) {
        this.dateIn = dateIn;
    }

    public Date getDateOut() {
        return dateOut;
    }

    public void setDateOut(Date checkOut) {
        this.dateOut = checkOut;
    }
    
    @Override
    public String toString() {
        return "Booking [ID=" + bookingId +
               ", ClientID=" + (client != null ? client.getClientId() : "null") +
               ", HotelRoomID=" + (hotelRoom != null ? hotelRoom.getHotelRoomId() : "null") +
               ", DateIn=" + DateUtils.formatDate(dateIn) +
               ", DateOut=" + DateUtils.formatDate(dateOut) + "]";
    }
}
