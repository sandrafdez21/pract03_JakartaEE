package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable 
@Getter @Setter @NoArgsConstructor 
public class DatosPago implements Serializable {

    private String numTarjeta;
    private int cvc;
    private int mesCaducidad;
    private int anhoCaducidad;

    @Enumerated(EnumType.STRING)
    private TipoTarjeta tipo;

}