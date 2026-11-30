/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : EventRepository.java
 * Description  : Dépôt en mémoire des événements et des inscriptions (données fictives).
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents.data;

import com.example.campusevents.model.Event;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Source de données unique de l'application. Les données sont conservées en mémoire
 * pour ce premier TP (la base de données sera ajoutée dans un TP ultérieur).
 */
public final class EventRepository {

    private static final String[] CATEGORIES = {
            Event.CATEGORY_CONFERENCE,
            Event.CATEGORY_ATELIER,
            Event.CATEGORY_SPORT,
            Event.CATEGORY_CULTUREL
    };

    private static EventRepository instance;

    private final List<Event> events = new ArrayList<>();
    private final Set<String> registrations = new LinkedHashSet<>();
    private int nextId = 1;

    private EventRepository() {
        seed();
    }

    public static synchronized EventRepository getInstance() {
        if (instance == null) {
            instance = new EventRepository();
        }
        return instance;
    }

    private String newId() {
        return "evt-" + (nextId++);
    }

    private void seed() {
        events.add(new Event(newId(),
                "Conférence IA & Éthique",
                Event.CATEGORY_CONFERENCE,
                Event.TYPE_ONSITE,
                "12 novembre 2026",
                "09:00",
                "Amphi A",
                "L'intelligence artificielle bouleverse nos métiers et notre société. "
                        + "Cette conférence réunit des enseignants-chercheurs et des professionnels "
                        + "pour discuter des enjeux éthiques, de la protection des données et de "
                        + "l'usage responsable des modèles génératifs.",
                120));

        events.add(new Event(newId(),
                "Atelier Développement Android",
                Event.CATEGORY_ATELIER,
                Event.TYPE_ONSITE,
                "18 novembre 2026",
                "14:30",
                "Salle B204",
                "Atelier pratique autour d'Android Studio : création d'activités, mise en page XML, "
                        + "gestion des événements et navigation avec Intent. Pensez à venir avec "
                        + "votre ordinateur portable.",
                30));

        events.add(new Event(newId(),
                "Tournoi de Football Inter-filières",
                Event.CATEGORY_SPORT,
                Event.TYPE_ONSITE,
                "21 novembre 2026",
                "10:00",
                "Terrain universitaire",
                "Le grand tournoi annuel revient ! Formez votre équipe de sept joueurs et affrontez "
                        + "les autres filières. Inscription obligatoire, arbitrage assuré par le "
                        + "bureau des sports.",
                200));

        events.add(new Event(newId(),
                "Soirée Culturelle : Nuit du Théâtre",
                Event.CATEGORY_CULTUREL,
                Event.TYPE_ONSITE,
                "25 novembre 2026",
                "19:00",
                "Auditorium",
                "Une soirée placée sous le signe du théâtre et de la musique, préparée par les clubs "
                        + "culturels de l'école. Entrée libre sur réservation, ouverture des portes "
                        + "trente minutes avant le spectacle.",
                150));

        events.add(new Event(newId(),
                "Conférence Cybersécurité",
                Event.CATEGORY_CONFERENCE,
                Event.TYPE_ONLINE,
                "2 décembre 2026",
                "11:00",
                "En ligne (Teams)",
                "Panorama des menaces actuelles, bonnes pratiques de sécurité et présentation des "
                        + "métiers de la cybersécurité par un expert du secteur. Le lien de connexion "
                        + "sera envoyé aux inscrits.",
                100));

        events.add(new Event(newId(),
                "Atelier CV & LinkedIn",
                Event.CATEGORY_ATELIER,
                Event.TYPE_ONSITE,
                "5 décembre 2026",
                "15:00",
                "Salle C101",
                "Apprenez à rédiger un CV efficace et à optimiser votre profil LinkedIn. "
                        + "Des recruteurs partenaires reliront vos documents à la fin de l'atelier.",
                25));

        events.add(new Event(newId(),
                "Course Solidaire 5 km",
                Event.CATEGORY_SPORT,
                Event.TYPE_ONSITE,
                "9 décembre 2026",
                "08:30",
                "Parc du campus",
                "Course ouverte à tous les étudiants, avec un parcours de 5 km autour du campus. "
                        + "Les dons récoltés seront remis à une association locale.",
                300));

        events.add(new Event(newId(),
                "Exposition Photo : Campus en Mouvement",
                Event.CATEGORY_CULTUREL,
                Event.TYPE_ONSITE,
                "12 décembre 2026",
                "16:00",
                "Hall principal",
                "Vernissage de l'exposition photo réalisée par les étudiants du club image. "
                        + "Une sélection de vingt clichés consacrés à la vie du campus.",
                80));

        // Une inscription de démonstration pour que l'écran « Mes inscriptions » soit parlant.
        Event demo = events.get(2);
        registrations.add(demo.getId());
        demo.incrementRegistered();
    }

    public static String[] getCategories() {
        return CATEGORIES.clone();
    }

    public List<Event> getEvents() {
        return new ArrayList<>(events);
    }

    public List<Event> getEventsByCategory(String category) {
        if (category == null) {
            return getEvents();
        }
        List<Event> filtered = new ArrayList<>();
        for (Event event : events) {
            if (category.equals(event.getCategory())) {
                filtered.add(event);
            }
        }
        return filtered;
    }

    public Event findEvent(String eventId) {
        if (eventId == null) {
            return null;
        }
        for (Event event : events) {
            if (event.getId().equals(eventId)) {
                return event;
            }
        }
        return null;
    }

    public Event addEvent(String title, String category, String type, String date, String time,
                          String location, String description, int seats) {
        Event event = new Event(newId(), title, category, type, date, time, location, description, seats);
        events.add(0, event);
        return event;
    }

    public boolean isRegistered(String eventId) {
        return registrations.contains(eventId);
    }

    public boolean register(String eventId) {
        Event event = findEvent(eventId);
        if (event == null || event.isFull() || registrations.contains(eventId)) {
            return false;
        }
        registrations.add(eventId);
        event.incrementRegistered();
        return true;
    }

    public boolean unregister(String eventId) {
        Event event = findEvent(eventId);
        if (event == null || !registrations.remove(eventId)) {
            return false;
        }
        event.decrementRegistered();
        return true;
    }

    public List<Event> getRegisteredEvents() {
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (registrations.contains(event.getId())) {
                result.add(event);
            }
        }
        return result;
    }
}
