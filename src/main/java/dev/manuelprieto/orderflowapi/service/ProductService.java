package dev.manuelprieto.orderflowapi.service;

import dev.manuelprieto.orderflowapi.dto.CreateProductRequest;
import dev.manuelprieto.orderflowapi.dto.ProductResponse;
import dev.manuelprieto.orderflowapi.entity.Product;
import dev.manuelprieto.orderflowapi.exception.DuplicateResourceException;
import dev.manuelprieto.orderflowapi.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request){

        if(productRepository.existsBySku(request.sku())){

            throw new DuplicateResourceException(
                    "Product with SKU '" + request.sku() + "' already exists"
            );
        }

        Product product = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price(),
                request.stockQuantity()

        );

        Product saved = productRepository.save(product);
        return ProductResponse.fromEntity(saved);

    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(){
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

}
