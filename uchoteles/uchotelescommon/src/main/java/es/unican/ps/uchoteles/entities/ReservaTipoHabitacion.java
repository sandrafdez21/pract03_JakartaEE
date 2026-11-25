package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor 
public class ReservaTipoHabitacion implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int numHabitaciones;

    @ManyToOne
    @JoinColumn(name="habit_FK")
    private Habitacion habitacion;

    public ReservaTipoHabitacion (int numHabitaciones, Habitacion habitacion) {
        this.numHabitaciones = numHabitaciones;
        this.habitacion = habitacion;
    }
    
}