package com.hostel.service;

import com.hostel.bean.Allocation;
import com.hostel.bean.Room;
import com.hostel.dao.AllocationDAO;
import com.hostel.dao.RoomDAO;
import com.hostel.util.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class HostelService {

    private RoomDAO roomDAO;
    private AllocationDAO allocationDAO;

    public HostelService() {
        this.roomDAO = new RoomDAO();
        this.allocationDAO = new AllocationDAO();
    }

    private void validateNonEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " must not be empty");
        }
    }

    public Room viewRoomDetails(String roomID) throws ValidationException {
        validateNonEmpty(roomID, "Room ID");
        return roomDAO.findRoom(roomID);
    }

    public List<Room> viewAllRooms() {
        return roomDAO.viewAllRooms();
    }

    public boolean addNewRoom(Room room) throws ValidationException {
        if (room == null) {
            throw new ValidationException("Room cannot be null");
        }
        validateNonEmpty(room.getRoomID(), "Room ID");
        validateNonEmpty(room.getRoomType(), "Room Type");

        if (room.getTotalUnits() < 0 || room.getCapacity() <= 0 || room.getOccupiedUnits() < 0) {
            throw new ValidationException("Units and capacity must be positive");
        }

        if (roomDAO.findRoom(room.getRoomID()) != null) {
            throw new ValidationException("Room ID already exists");
        }

        return roomDAO.insertRoom(room);
    }

    public boolean removeRoom(String roomID) throws ValidationException, ActiveAllocationException {
        validateNonEmpty(roomID, "Room ID");
        Room r = roomDAO.findRoom(roomID);
        if (r == null) {
            return false;
        }

        if (roomDAO.hasActiveAllocations(roomID)) {
            throw new ActiveAllocationException("Room has active allocations");
        }

        return roomDAO.deleteRoom(roomID);
    }

    public boolean allocateStudent(String roomID, String studentID, String studentName)
            throws ValidationException, NoVacancyException {

        validateNonEmpty(roomID, "Room ID");
        validateNonEmpty(studentID, "Student ID");
        validateNonEmpty(studentName, "Student Name");

        Room room = roomDAO.findRoom(roomID);
        if (room == null) {
            return false;
        }

        if (room.getOccupiedUnits() >= room.getTotalUnits()) {
            throw new NoVacancyException("No vacancy in room " + roomID);
        }

        Connection con = null;
        try {
            con = DBUtil.getDBConnection();

            int newOccupied = room.getOccupiedUnits() + 1;
            String updateSql = "UPDATE ROOM_TBL SET OCCUPIED_UNITS = ? WHERE ROOM_ID = ?";
            try (var ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, newOccupied);
                ps.setString(2, roomID);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return false;
                }
            }

            int allocID = allocationDAO.generateAllocationID();
            if (allocID <= 0) {
                con.rollback();
                return false;
            }

            Allocation alloc = new Allocation();
            alloc.setAllocationID(allocID);
            alloc.setRoomID(roomID);
            alloc.setStudentID(studentID);
            alloc.setStudentName(studentName);
            alloc.setAllocateDate(new Date());
            alloc.setVacateDate(null);

            boolean ok = allocationDAO.recordAllocation(alloc, con);
            if (!ok) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
        return false;
    }

    public boolean vacateStudent(int allocationID) throws ValidationException {
        if (allocationID < 0) {
            throw new ValidationException("Allocation ID must be non-negative");
        }

        Allocation alloc = allocationDAO.findAllocation(allocationID);
        if (alloc == null) {
            return false;
        }

        String roomID = alloc.getRoomID();
        Room room = roomDAO.findRoom(roomID);
        if (room == null) {
            return false;
        }

        Connection con = null;
        try {
            con = DBUtil.getDBConnection();

            int newOccupied = room.getOccupiedUnits() - 1;
            if (newOccupied < 0) newOccupied = 0;

            String updateSql = "UPDATE ROOM_TBL SET OCCUPIED_UNITS = ? WHERE ROOM_ID = ?";
            try (var ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, newOccupied);
                ps.setString(2, roomID);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return false;
                }
            }

            boolean removed = allocationDAO.removeAllocation(allocationID, con);
            if (!removed) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
        return false;
    }
}
