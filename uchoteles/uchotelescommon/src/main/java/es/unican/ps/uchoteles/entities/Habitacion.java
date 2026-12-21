package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name="Habitaciones")
@Getter @Setter @NoArgsConstructor 
public class Habitacion implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="precNoch")
    private double precioPorNoche;
    @Column(name="dispo")
    private int disponibles;

    @Enumerated(EnumType.STRING)
    private TipoHabitacion tipo;

    public Habitacion (double precioPorNoche, int disponibles, TipoHabitacion tipo) {
        this.precioPorNoche = precioPorNoche;
        this.disponibles = disponibles;
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Habitacion)) return false;
        Habitacion otra = (Habitacion) o;
        return id != 0 && id == otra.getId();
    }

    @Override
    public int hashCode() {
        return Habitacion.class.hashCode();
    }

}