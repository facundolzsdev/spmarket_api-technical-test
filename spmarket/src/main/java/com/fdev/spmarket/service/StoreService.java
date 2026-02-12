package com.fdev.spmarket.service;

import com.fdev.spmarket.exception.ResourceNotFoundException;
import com.fdev.spmarket.mapper.StoreMapper;
import com.fdev.spmarket.model.domain.Store;
import com.fdev.spmarket.model.dto.StoreDTO;
import com.fdev.spmarket.repository.StoreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository repository;
    private final StoreMapper mapper;

    public StoreDTO create(StoreDTO dto) {
        Store store = mapper.toEntity(dto);
        Store savedStore = repository.save(store);
        return mapper.toDTO(savedStore);
    }

    public StoreDTO update(Long id, StoreDTO dto) {
        Store store = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Store", id));

        mapper.updateFromDTO(dto, store);
        Store updatedStore = repository.save(store);
        return mapper.toDTO(updatedStore);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Store", id);
        }
        repository.deleteById(id);
    }

    public StoreDTO findById(Long id) {
        Store store = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Store", id));
        return mapper.toDTO(store);
    }

    public List<StoreDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }
}
