package com.hostel.dao;

import com.hostel.bean.Room;
import com.hostel.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public Room findRoom(String roomID) {
        String sql = "SELECT ROOM_ID, ROOM_TYPE, TOTAL_UNITS, OCCUPIED_UNITS, CAPACITY " +
                     "FROM ROOM_TBL WHERE ROOM_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roomID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Room r = new Room();
                    r.setRoomID(rs.getString("ROOM_ID"));
                    r.setRoomType(rs.getString("ROOM_TYPE"));
                    r.setTotalUnits(rs.getInt("TOTAL_UNITS"));
                    r.setOccupiedUnits(rs.getInt("OCCUPIED_UNITS"));
                    r.setCapacity(rs.getInt("CAPACITY"));
                    return r;
                }
            }
            con.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Room> viewAllRooms() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT ROOM_ID, ROOM_TYPE, TOTAL_UNITS, OCCUPIED_UNITS, CAPACITY FROM ROOM_TBL";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Room r = new Room();
                r.setRoomID(rs.getString("ROOM_ID"));
                r.setRoomType(rs.getString("ROOM_TYPE"));
                r.setTotalUnits(rs.getInt("TOTAL_UNITS"));
                r.setOccupiedUnits(rs.getInt("OCCUPIED_UNITS"));
                r.setCapacity(rs.getInt("CAPACITY"));
                list.add(r);
            }
            con.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertRoom(Room room) {
        String sql = "INSERT INTO ROOM_TBL (ROOM_ID, ROOM_TYPE, TOTAL_UNITS, OCCUPIED_UNITS, CAPACITY) " +
                     "VALUES (?,?,?,?,?)";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, room.getRoomID());
            ps.setString(2, room.getRoomType());
            ps.setInt(3, room.getTotalUnits());
            ps.setInt(4, room.getOccupiedUnits());
            ps.setInt(5, room.getCapacity());

            int rows = ps.executeUpdate();
            con.commit();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateOccupiedUnits(String roomID, int newCount) {
        String sql = "UPDATE ROOM_TBL SET OCCUPIED_UNITS = ? WHERE ROOM_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, newCount);
            ps.setString(2, roomID);
            int rows = ps.executeUpdate();
            con.commit();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteRoom(String roomID) {
        String sql = "DELETE FROM ROOM_TBL WHERE ROOM_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, roomID);
            int rows = ps.executeUpdate();
            con.commit();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // helper for service-layer validation of active allocations
    public boolean hasActiveAllocations(String roomID) {
        String sql = "SELECT COUNT(*) FROM ALLOCATION_TBL " +
                     "WHERE ROOM_ID = ? AND VACATE_DATE IS NULL";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, roomID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    con.commit();
                    return count > 0;
                }
            }
            con.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
