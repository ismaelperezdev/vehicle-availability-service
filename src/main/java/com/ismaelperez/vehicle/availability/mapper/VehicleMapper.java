package com.ismaelperez.vehicle.availability.mapper;

import com.ismaelperez.vehicle.availability.dto.ExternalVehicleDto;
import com.ismaelperez.vehicle.availability.model.Vehicle;
import com.ismaelperez.vehicle.availability.model.VehicleLocation;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    @Mapping(target = "type", source = "resourceType")
    @Mapping(target = "location", source = ".", qualifiedByName = "toLocation")
    Vehicle toDomain(ExternalVehicleDto externalVehicleDto);

    List<Vehicle> toDomainList(List<ExternalVehicleDto> externalVehicles);

    @Named("toLocation")
    default VehicleLocation toLocation(ExternalVehicleDto externalVehicleDto) {
        return new VehicleLocation(externalVehicleDto.y(), externalVehicleDto.x());
    }
}
