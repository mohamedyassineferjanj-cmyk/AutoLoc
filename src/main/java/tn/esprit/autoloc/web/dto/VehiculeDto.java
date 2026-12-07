package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor   // constructeur (marque, immatriculation, modele) utilisé par le JPQL
public class VehiculeDto {

    private String marque;
    private String immatriculation;
    private String modele;
}