package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    private Entreprise sample() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        e.setNom("Esprit");
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_shouldSaveAndReturnIt() {
        Entreprise e = sample();
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise result = service.addEntreprise(e);

        assertEquals("Esprit", result.getNom());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_shouldSaveAndReturnIt() {
        Entreprise e = sample();
        e.setAdresse("Ariana");
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertEquals("Ariana", service.updateEntreprise(e).getAdresse());
    }

    @Test
    void deleteEntreprise_shouldCallRepository() {
        service.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_shouldReturnEntrepriseWhenFound() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(sample()));

        assertEquals("Esprit", service.getEntrepriseById(1L).getNom());
    }

    @Test
    void getEntrepriseById_shouldReturnNullWhenMissing() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_shouldReturnTheList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(sample()));

        assertEquals(1, service.getAllEntreprises().size());
    }
}
