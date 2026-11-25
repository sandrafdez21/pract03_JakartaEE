package es.unican.ps.uchoteles.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter @Setter @NoArgsConstructor 
public class Reserva implements Serializable {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;

    private double importe;

    @ManyToOne 
    @JoinColumn(name="Hotel_FK")
    private Hotel hotel;

    @ManyToOne
    @JoinColumn(name="Clien_FK")
    private Cliente cliente;

    @Embedded
    private DatosPago datosPago;

    @OneToMany 
    @JoinColumn(name="Reser_FK")
    private List<ReservaTipoHabitacion> habitacionesReservadas;

    
}