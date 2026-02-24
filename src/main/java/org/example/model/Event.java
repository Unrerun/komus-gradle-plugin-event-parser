
package org.example.model;

import java.util.Map;

public class Event {
    private int id;
    private String eventName;
    private String timestamp;
    private String actionType;
    private Map<String, Object> payload;

    public Event() {}

    public Event(int id, String eventName, String timestamp, String actionType, Map<String, Object> payload) {
        this.id = id;
        this.eventName = eventName;
        this.timestamp = timestamp;
        this.actionType = actionType;
        this.payload = payload;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }

    @Override
    public String toString() {
        return "Event{id=" + id + ", eventName='" + eventName + "', actionType='" + actionType + "'}";
    }
}
