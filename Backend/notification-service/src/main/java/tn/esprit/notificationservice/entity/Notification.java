package tn.esprit.notificationservice.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.*;

@Document(collection = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id private String id;
    @Indexed private String destinataireId;
    private Canal canal;
    private String type;
    private String titre;
    private String contenu;
    private StatutNotification statut;
    private Integer tentatives;
    private String evenementSource;
    @Indexed(expireAfter = "90d")
    private LocalDateTime dateCreation;
    private LocalDateTime dateEnvoiPrevue;
    private LocalDateTime dateEnvoi;
    private boolean lue;
}