package com.carebeforecare.prehospitalcare_platform.controller;

import com.carebeforecare.prehospitalcare_platform.model.entity.Medication;
import com.carebeforecare.prehospitalcare_platform.service.MedicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MedicationControllerTest {
    
    @Mock
    private MedicationService medicationService;
    
    @InjectMocks
    private MedicationController medicationController;
    
    private MockMvc mockMvc;
    
    private Medication paracetamol;
    private Medication
    ibuprofen;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(medicationController).build();
        
        paracetamol = new Medication();
        paracetamol.setId(1L);
        paracetamol.setName("Paracetamol");
        paracetamol.setGenericName("Acetaminophen");
        paracetamol.setDrugClass("Analgesic");
        paracetamol.setPrescriptionRequired(false);
        
        ibuprofen = new Medication();
        ibuprofen.setId(2L);
        ibuprofen.setName("Ibuprofen");
        ibuprofen.setGenericName("Ibuprofen");
        ibuprofen.setDrugClass("NSAID");
        ibuprofen.setPrescriptionRequired(false);
    }
    
    @Test
    void testGetAllMedications() throws Exception {
        // Arrange
        List<Medication> medications = Arrays.asList(paracetamol, ibuprofen);
        when(medicationService.getAllMedications()).thenReturn(medications);
        when(medicationService.getAllDrugClasses()).thenReturn(Arrays.asList("Analgesic", "NSAID"));
        
        // Act & Assert
        mockMvc.perform(get("/medications"))
                .andExpect(status().isOk())
                .andExpect(view().name("medications/list"))
                .andExpect(model().attributeExists("medications"))
                .andExpect(model().attributeExists("drugClasses"))
                .andExpect(model().attribute("medications", medications));
        
        verify(medicationService, times(1)).getAllMedications();
        verify(medicationService, times(1)).getAllDrugClasses();
    }
    
    @Test
    void testGetMedicationDetails() throws Exception {
        // Arrange
        when(medicationService.getMedicationById(1L)).thenReturn(paracetamol);
        
        // Act & Assert
        mockMvc.perform(get("/medications/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("medications/details"))
                .andExpect(model().attributeExists("medication"))
                .andExpect(model().attribute("medication", paracetamol));
        
        verify(medicationService, times(1)).getMedicationById(1L);
    }
    
    @Test
    void testSearchMedications() throws Exception {
        // Arrange
        List<Medication> medications = Arrays.asList(paracetamol);
        when(medicationService.searchMedications("paracetamol")).thenReturn(medications);
        when(medicationService.getAllDrugClasses()).thenReturn(Arrays.asList("Analgesic"));
        
        // Act & Assert
        mockMvc.perform(get("/medications/search")
                .param("keyword", "paracetamol"))
                .andExpect(status().isOk())
                .andExpect(view().name("medications/list"))
                .andExpect(model().attributeExists("medications"))
                .andExpect(model().attributeExists("searchKeyword"))
                .andExpect(model().attribute("medications", medications))
                .andExpect(model().attribute("searchKeyword", "paracetamol"));
        
        verify(medicationService, times(1)).searchMedications("paracetamol");
        verify(medicationService, times(1)).getAllDrugClasses();
    }
    
    @Test
    void testGetMedicationsByClass() throws Exception {
        // Arrange
        List<Medication> medications = Arrays.asList(paracetamol);
        when(medicationService.getMedicationsByDrugClass("Analgesic")).thenReturn(medications);
        when(medicationService.getAllDrugClasses()).thenReturn(Arrays.asList("Analgesic", "NSAID"));
        
        // Act & Assert
        mockMvc.perform(get("/medications/class/Analgesic"))
                .andExpect(status().isOk())
                .andExpect(view().name("medications/list"))
                .andExpect(model().attributeExists("medications"))
                .andExpect(model().attributeExists("drugClass"))
                .andExpect(model().attribute("medications", medications))
                .andExpect(model().attribute("drugClass", "Analgesic"));
        
        verify(medicationService, times(1)).getMedicationsByDrugClass("Analgesic");
        verify(medicationService, times(1)).getAllDrugClasses();
    }
    
    @Test
    void testShowCreateForm() throws Exception {
        // Arrange
        when(medicationService.getAllDrugClasses()).thenReturn(Arrays.asList("Analgesic", "NSAID"));
        
        // Act & Assert
        mockMvc.perform(get("/medications/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("medications/create"))
                .andExpect(model().attributeExists("medication"))
                .andExpect(model().attributeExists("drugClasses"));
        
        verify(medicationService, times(1)).getAllDrugClasses();
    }
    
    @Test
    void testCreateMedication() throws Exception {
        // Arrange
        when(medicationService.saveMedication(any(Medication.class))).thenReturn(paracetamol);
        
        // Act & Assert
        mockMvc.perform(post("/medications/create")
                .param("name", "Paracetamol")
                .param("genericName", "Acetaminophen")
                .param("drugClass", "Analgesic")
                .param("prescriptionRequired", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/medications"));
        
        verify(medicationService, times(1)).saveMedication(any(Medication.class));
    }
}