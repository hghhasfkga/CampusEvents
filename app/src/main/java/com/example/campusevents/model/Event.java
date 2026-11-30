/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : Event.java
 * Description  : Modèle de données représentant un événement universitaire.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents.model;

/**
 * Événement affiché dans l'application (données fictives au TP 1).
 */
public class Event {

    public static final String CATEGORY_CONFERENCE = "conference";
    public static final String CATEGORY_ATELIER = "atelier";
    public static final String CATEGORY_SPORT = "sport";
    public static final String CATEGORY_CULTUREL = "culturel";

    public static final String TYPE_ONSITE = "onsite";
    public static final String TYPE_ONLINE = "online";

    private final String id;
    private final String title;
    private final String category;
    private final String type;
    private final String date;
    private final String time;
    private final String location;
    private final String description;
    private final int seats;
    private int registeredCount;

    public Event(String id, String title, String category, String type, String date, String time,
                 String location, String description, int seats) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.type = type;
        this.date = date;
        this.time = time;
        this.location = location;
        this.description = description;
        this.seats = seats;
        this.registeredCount = 0;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public int getSeats() {
        return seats;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public int getRemainingSeats() {
        return Math.max(0, seats - registeredCount);
    }

    public boolean isFull() {
        return getRemainingSeats() <= 0;
    }

    public void incrementRegistered() {
        if (registeredCount < seats) {
            registeredCount++;
        }
    }

    public void decrementRegistered() {
        if (registeredCount > 0) {
            registeredCount--;
        }
    }
}
