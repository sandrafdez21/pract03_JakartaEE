package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter @Setter @NoArgsConstructor 
public class Cliente implements Serializable {

    @Id
    private String dni;

    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private String email;

}