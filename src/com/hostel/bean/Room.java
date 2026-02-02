package com.hostel.bean;

public class Room {
    private String roomID;
    private String roomType;
    private int totalUnits;
    private int occupiedUnits;
    private int capacity;

    public String getRoomID() {
        return roomID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(int totalUnits) {
        this.totalUnits = totalUnits;
    }

    public int getOccupiedUnits() {
        return occupiedUnits;
    }

    public void setOccupiedUnits(int occupiedUnits) {
        this.occupiedUnits = occupiedUnits;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return "Room [roomID=" + roomID +
               ", roomType=" + roomType +
               ", totalUnits=" + totalUnits +
               ", occupiedUnits=" + occupiedUnits +
               ", capacity=" + capacity + "]";
    }
}
