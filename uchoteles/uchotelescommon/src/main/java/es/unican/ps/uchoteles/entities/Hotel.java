package es.unican.ps.uchoteles.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name="Hoteles")
@Getter @Setter @NoArgsConstructor 
public class Hotel implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;

    @Column(name="direc")
    private String direccion;
    @Column(name="localid")
    private String localidad;

    @Enumerated(EnumType.STRING)
    @Column(name="cat")
    private Categoria categoria;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name="Hotel_FK")
    private List<Habitacion> habitaciones = new ArrayList<Habitacion>();

    @OneToMany(mappedBy="hotel")
    private List<Reserva> reservas = new ArrayList<Reserva>();

    public Hotel(String nombre, String direccion, String localidad, Categoria categoria) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.localidad = localidad;
        this.categoria = categoria;
        habitaciones = new ArrayList<Habitacion>();
        reservas = new ArrayList<Reserva>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hotel)) return false;
        Hotel otro = (Hotel) o;
        return id != 0 && id == otro.id;
    }

    @Override
    public int hashCode() {
        return Hotel.class.hashCode();
    }

}