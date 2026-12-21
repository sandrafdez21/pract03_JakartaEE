package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable 
@Getter @Setter @NoArgsConstructor 
public class DatosPago implements Serializable {

    @Column(name="numTarje")
    private String numTarjeta;
    private int cvc;
    @Column(name="mesCaduc")
    private int mesCaducidad;
    @Column(name="anhoCadu")
    private int anhoCaducidad;

    @Enumerated(EnumType.STRING)
    private TipoTarjeta tipo;

}