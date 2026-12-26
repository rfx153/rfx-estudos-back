package rfx_estudos.domain;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "prazos")
public class Prazo extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "data_prevista")
    private LocalDate dataPrevista;
    public Long getId() { return id; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public void setDataPrevista(LocalDate dataPrevista) { this.dataPrevista = dataPrevista; }
}
