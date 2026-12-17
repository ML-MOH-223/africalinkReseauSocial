package com.africalink.social.service;

import java.util.function.BooleanSupplier;

/**
 * Règle métier unique de visibilité des publications, réutilisée par :
 * - le fil d'actualité ({@code PublicationDAO} / {@code FeedService}) ;
 * - l'accès aux pièces jointes ({@code MediaStorageService}) ;
 * - les interactions ({@code react}, {@code comment}, {@code report}).
 */
public final class PublicationVisibilityPolicy {

    public static final String PUBLIC = "public";
    public static final String ABONNES = "abonnes";
    public static final String PRIVE = "prive";

    /**
     * Prédicat HQL équivalent à {@link #canView(Integer, String, Integer, BooleanSupplier)}
     * pour le pré-filtrage en base sur l'alias {@code p} avec paramètre {@code :uid}.
     */
    public static final String HQL_VISIBLE_PREDICATE =
            "p.visibilite = '" + PUBLIC + "' OR p.auteur.idUtilisateur = :uid "
                    + "OR (p.visibilite = '" + ABONNES + "' AND p.auteur.idUtilisateur IN "
                    + "(SELECT a.id.idAbonnement FROM Abonnement a WHERE a.id.idAbonne = :uid))";

    private PublicationVisibilityPolicy() {
    }

    /**
     * Normalise une valeur de visibilité reçue d'un formulaire.
     */
    public static String normalize(String rawVisibility) {
        if (ABONNES.equals(rawVisibility) || PRIVE.equals(rawVisibility)) {
            return rawVisibility;
        }
        return PUBLIC;
    }

    /**
     * Détermine si {@code requesterUserId} a le droit de voir/interagir avec une publication.
     *
     * @param authorId        identifiant de l'auteur de la publication
     * @param visibility      visibilité ('public', 'abonnes', 'prive')
     * @param requesterUserId identifiant de l'utilisateur connecté
     * @param isFollowerCheck fournisseur paresseux vérifiant si {@code requesterUserId} suit {@code authorId}
     */
    public static boolean canView(Integer authorId, String visibility,
                                  Integer requesterUserId, BooleanSupplier isFollowerCheck) {
        if (authorId == null || requesterUserId == null) {
            return false;
        }
        if (authorId.equals(requesterUserId)) {
            return true;
        }
        if (PUBLIC.equals(visibility)) {
            return true;
        }
        if (ABONNES.equals(visibility)) {
            return isFollowerCheck != null && isFollowerCheck.getAsBoolean();
        }
        return false;
    }
}
