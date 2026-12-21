package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter @Setter @NoArgsConstructor 
@Table(name="Clientes")
public class Cliente implements Serializable {

    @Id
    private String dni;

    private String nombre;
    @Column(name="apelli1")
    private String primerApellido;
    @Column(name="apelli2")
    private String segundoApellido;
    private String email;

}