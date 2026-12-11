package veterinaria.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mascota")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50, nullable = false)
    private String nombre;

    @Column(length = 30, nullable = false)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", length = 80, nullable = false)
    private String nombreDueno;

    @Column(name = "telefono_dueno", length = 20)
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.PERSIST)
    private List<Visita> visitas = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombreDueno() {
        return nombreDueno;
    }

    public void setNombreDueno(String nombreDueno) {
        this.nombreDueno = nombreDueno;
    }

    public String getTelefonoDueno() {
        return telefonoDueno;
    }

    public void setTelefonoDueno(String telefonoDueno) {
        this.telefonoDueno = telefonoDueno;
    }

    public LocalDate getUltimaVisita() {
        return ultimaVisita;
    }

    public void setUltimaVisita(LocalDate ultimaVisita) {
        this.ultimaVisita = ultimaVisita;
    }

    public List<Visita> getVisitas() {
        return visitas;
    }

    public void setVisitas(List<Visita> visitas) {
        List<Visita> nuevasVisitas = visitas == null ? List.of() : new ArrayList<>(visitas);
        for (Visita visita : this.visitas) {
            visita.setMascota(null);
        }
        this.visitas.clear();
        for (Visita visita : nuevasVisitas) {
            addVisita(visita);
        }
    }

    public void addVisita(Visita visita) {
        Mascota anterior = visita.getMascota();
        if (anterior != null && anterior != this) {
            anterior.removeVisita(visita);
        }
        if (!visitas.contains(visita)) {
            visitas.add(visita);
        }
        visita.setMascota(this);
    }

    public void removeVisita(Visita visita) {
        if (visitas.remove(visita)) {
            visita.setMascota(null);
        }
    }
}
