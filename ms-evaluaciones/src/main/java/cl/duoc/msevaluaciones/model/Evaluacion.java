package cl.duoc.msevaluaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA: cada objeto es una fila de la tabla "evaluaciones" en MySQL.
 * Es la evaluación que un docente aplica en terreno a un alumno o grupo.
 */
@Entity
@Table(name = "evaluaciones")
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Los clientes antiguos no envían clave. MySQL admite varios NULL en un índice único.
    @Column(name = "clave_envio", unique = true, length = 36)
    private String claveEnvio;

    public void setClaveEnvio(String claveEnvio) {
        this.claveEnvio = claveEnvio;
    }

    @Column(nullable = false, length = 120)
    private String rubrica;          // nombre de la rúbrica aplicada

    @Column(name = "docente_correo", nullable = false, length = 120)
    private String docenteCorreo;    // quién evaluó (correo de ms-usuarios)

    @Column(nullable = false, length = 80)
    private String evaluado;         // alumno o grupo

    @Column(nullable = false, length = 20)
    private String tipo;             // "Individual" o "Grupal"

    @Column(nullable = false, length = 60)
    private String sede;

    // Nota en centésimas (436 = 4,36) para no perder los dos decimales
    @Column(name = "nota_centesimas", nullable = false)
    private Integer notaCentesimas;

    @Column(name = "porcentaje_logro", nullable = false)
    private Integer porcentajeLogro;

    @Column(columnDefinition = "TEXT")
    private String detalle;          // "criterio|nivel" por línea

    @Column(length = 500)
    private String comentario;

    private Double latitud;
    private Double longitud;

    @Column(nullable = false)
    private Long fecha;              // milisegundos desde 1970 (igual que la app)

    public Evaluacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRubrica() { return rubrica; }
    public void setRubrica(String rubrica) { this.rubrica = rubrica; }

    public String getDocenteCorreo() { return docenteCorreo; }
    public void setDocenteCorreo(String docenteCorreo) { this.docenteCorreo = docenteCorreo; }

    public String getEvaluado() { return evaluado; }
    public void setEvaluado(String evaluado) { this.evaluado = evaluado; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getSede() { return sede; }
    public void setSede(String sede) { this.sede = sede; }

    public Integer getNotaCentesimas() { return notaCentesimas; }
    public void setNotaCentesimas(Integer notaCentesimas) { this.notaCentesimas = notaCentesimas; }

    public Integer getPorcentajeLogro() { return porcentajeLogro; }
    public void setPorcentajeLogro(Integer porcentajeLogro) { this.porcentajeLogro = porcentajeLogro; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    public Long getFecha() { return fecha; }
    public void setFecha(Long fecha) { this.fecha = fecha; }
}
