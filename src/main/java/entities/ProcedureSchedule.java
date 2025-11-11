package entities;

import java.util.Date;

import annotations.Column;
import annotations.Entity;
import annotations.GeneratedValue;
import annotations.Id;
import annotations.ManyToOne;
import utils.DateUtils;

@Entity(tableName = "ProcedureSchedule")
public class ProcedureSchedule {

    @Id
    @GeneratedValue
    @Column(name = "schedule_id", nullable = false)
    private Integer scheduleId;

    @Column(name = "procedure_id", nullable = false)
    private Integer procedureId;

    @Column(name = "room_id", nullable = false)
    private Integer roomId;

    @Column(name = "staff_id", nullable = false)
    private Integer staffId;

    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    @ManyToOne(columnName = "procedure_id")
    private ProcedureEntity procedure;

    @ManyToOne(columnName = "room_id")
    private RoomProcedure room;

    @ManyToOne(columnName = "staff_id")
    private Staff staff;

    @ManyToOne(columnName = "booking_id")
    private Booking booking;

    @Column(name = "date_time", nullable = false)
    private Date dateTime;

    public Integer getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Integer scheduleId) {
        this.scheduleId = scheduleId;
    }

    public Integer getProcedureId() {
        return procedureId;
    }

    public void setProcedureId(Integer procedureId) {
        this.procedureId = procedureId;
    }

    public ProcedureEntity getProcedure() {
        return procedure;
    }

    public void setProcedure(ProcedureEntity procedure) {
        this.procedure = procedure;
        this.procedureId = (procedure != null) ? procedure.getProcedureId() : null;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public RoomProcedure getRoom() {
        return room;
    }

    public void setRoom(RoomProcedure room) {
        this.room = room;
        this.roomId = (room != null) ? room.getRoomId() : null;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
        this.staffId = (staff != null) ? staff.getStaffId() : null;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
        this.bookingId = (booking != null) ? booking.getBookingId() : null;
    }

    public Date getDateTime() {
        return dateTime;
    }

    public void setDateTime(Date dateTime) {
        this.dateTime = dateTime;
    }

    @Override
    public String toString() {
        return "ProcedureSchedule [ID=" + scheduleId +
               ", ProcID=" + (procedure != null ? procedure.getProcedureId() : "null") +
               ", RoomID=" + (room != null ? room.getRoomId() : "null") +
               ", StaffID=" + (staff != null ? staff.getStaffId() : "null") +
               ", BookingID=" + (booking != null ? booking.getBookingId() : "null") +
               ", DateTime=" + DateUtils.formatTimestamp(dateTime) + "]";
    }
}