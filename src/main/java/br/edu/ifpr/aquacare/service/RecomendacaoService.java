package br.edu.ifpr.aquacare.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifpr.aquacare.entity.Animal;
import br.edu.ifpr.aquacare.entity.AnimalAquario;
import br.edu.ifpr.aquacare.entity.Aquario;
import br.edu.ifpr.aquacare.enums.TipoAgua;
import br.edu.ifpr.aquacare.repository.AnimalAquarioRepository;
import br.edu.ifpr.aquacare.repository.AnimalRepository;

@Service
public class RecomendacaoService {
    private final AnimalAquarioRepository animalAquarioRepository;
    private final AnimalRepository animalRepository;
    private final CompatibilidadeService compatibilidadeService;
    private final AquarioService aquarioService;
    private final AnaliseParametroService analiseParametroService;

    public RecomendacaoService(AnimalAquarioRepository animalAquarioRepository, AnimalRepository animalRepository,
            CompatibilidadeService compatibilidadeService, AquarioService aquarioService,
            AnaliseParametroService analiseParametroService) {
        this.animalAquarioRepository = animalAquarioRepository;
        this.animalRepository = animalRepository;
        this.compatibilidadeService = compatibilidadeService;
        this.aquarioService = aquarioService;
        this.analiseParametroService = analiseParametroService;
    }

    // Campos nulos não se aplicam ao aquário (ex.: KH só em marinho, CO2 só com injeção, gH sem faixa cadastrada).
    public record ParametrosIdeais(float phMin, float phMax, float tempMin, float tempMax,
            float amoniaToxicaMax, float nitritoMax, float nitratoMax,
            Float ghMin, Float ghMax, Float salinidadeMin, Float salinidadeMax,
            Float khMin, Float khMax, Float calcioMin, Float calcioMax, Float magnesioMin, Float magnesioMax,
            Float co2Max, float odMin) {
    }

    public ParametrosIdeais sugerirParametrosIdeais(int idAquario) {
        List<AnimalAquario> associados = animalAquarioRepository.findByAquarioId(idAquario);

        if (associados.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aquário não possui animais associados para calcular parâmetros ideais.");
        }

        Aquario aquario = aquarioService.buscarPorId(idAquario);
        boolean marinho = aquario.getTipoAgua() == TipoAgua.MARINHO;

        float phMin = Float.NEGATIVE_INFINITY;
        float phMax = Float.POSITIVE_INFINITY;
        float tempMin = Float.NEGATIVE_INFINITY;
        float tempMax = Float.POSITIVE_INFINITY;
        Float ghMin = null;
        Float ghMax = null;
        Float salinidadeMin = null;
        Float salinidadeMax = null;
        float amoniaToxicaMax = Float.POSITIVE_INFINITY;
        float nitritoMax = Float.POSITIVE_INFINITY;
        float nitratoMax = Float.POSITIVE_INFINITY;

        for (AnimalAquario animalAquario : associados) {
            Animal animal = animalAquario.getAnimal();
            phMin = Math.max(phMin, animal.getPhMin());
            phMax = Math.min(phMax, animal.getPhMax());
            tempMin = Math.max(tempMin, animal.getTempMin());
            tempMax = Math.min(tempMax, animal.getTempMax());

            if (animal.getGhMin() != null && animal.getGhMax() != null) {
                ghMin = ghMin == null ? animal.getGhMin() : Math.max(ghMin, animal.getGhMin());
                ghMax = ghMax == null ? animal.getGhMax() : Math.min(ghMax, animal.getGhMax());
            }
            if (marinho && animal.getSalinidadeMin() != null && animal.getSalinidadeMax() != null) {
                salinidadeMin = salinidadeMin == null ? animal.getSalinidadeMin()
                        : Math.max(salinidadeMin, animal.getSalinidadeMin());
                salinidadeMax = salinidadeMax == null ? animal.getSalinidadeMax()
                        : Math.min(salinidadeMax, animal.getSalinidadeMax());
            }

            amoniaToxicaMax = Math.min(amoniaToxicaMax, analiseParametroService.limiteNH3(animal));
            nitritoMax = Math.min(nitritoMax, analiseParametroService.limiteNitrito(animal));
            nitratoMax = Math.min(nitratoMax, analiseParametroService.limiteNitrato(animal));
        }

        boolean semGhEmComum = ghMin != null && ghMin > ghMax;
        boolean semSalinidadeEmComum = salinidadeMin != null && salinidadeMin > salinidadeMax;
        if (phMin > phMax || tempMin > tempMax || semGhEmComum || semSalinidadeEmComum) {
            throw new IllegalArgumentException("As espécies deste aquário não têm uma faixa de pH, temperatura, gH ou salinidade em comum. Consulte os alertas de compatibilidade no diagnóstico.");
        }

        return new ParametrosIdeais(phMin, phMax, tempMin, tempMax,
                amoniaToxicaMax, nitritoMax, nitratoMax,
                ghMin, ghMax, salinidadeMin, salinidadeMax,
                marinho ? AnaliseParametroService.KH_MIN : null,
                marinho ? AnaliseParametroService.KH_MAX : null,
                marinho ? AnaliseParametroService.CALCIO_MIN : null,
                marinho ? AnaliseParametroService.CALCIO_MAX : null,
                marinho ? AnaliseParametroService.MAGNESIO_MIN : null,
                marinho ? AnaliseParametroService.MAGNESIO_MAX : null,
                aquario.isInjecaoCO2() ? AnaliseParametroService.CO2_MAXIMO : null,
                AnaliseParametroService.OD_MINIMO);
    }

    public List<Animal> sugerirEspecies(int idAquario){
        boolean aquarioMarinho = aquarioService.buscarPorId(idAquario).getTipoAgua() == TipoAgua.MARINHO;
        List<Integer> jaNoAquario = animalAquarioRepository.findByAquarioId(idAquario).stream()
            .map(aa -> aa.getAnimal().getIdAnimal())
            .toList();
        return animalRepository.findAll().stream()
            .filter(candidato -> candidato.isDeAguaSalgada() == aquarioMarinho)
            .filter(candidato -> compatibilidadeService.isCompativel(idAquario, candidato))
            .filter(candidato -> !jaNoAquario.contains(candidato.getIdAnimal()))
            .toList();
        }
    }
