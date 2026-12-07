package rfx_estudos.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rfx_estudos.domain.TipoDiscursiva;

@RestController
@RequestMapping("/api/tipos-discursiva")
@CrossOrigin(origins = "${app.frontend.url}")
public class TipoDiscursivaController {

    @GetMapping
    public List<TipoDiscursiva> listar() {
        return List.of(TipoDiscursiva.values());
    }
}
