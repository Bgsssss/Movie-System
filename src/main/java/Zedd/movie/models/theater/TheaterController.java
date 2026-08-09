package Zedd.movie.models.theater;

import Zedd.movie.common.PagingResponse;
import Zedd.movie.common.WebResponse;
import Zedd.movie.models.theater.req.CreateTheaterRequest;
import Zedd.movie.models.theater.req.SearchTheaterRequest;
import Zedd.movie.models.theater.req.UpdateTheaterRequest;
import Zedd.movie.models.theater.res.TheaterResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/theaters")
@RequiredArgsConstructor
@Tag(name = "Theater", description = "Theater API")
public class TheaterController {

  private final TheaterService theaterService;

  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public WebResponse<TheaterResponse> createTheater(@Valid @RequestBody CreateTheaterRequest request){
    TheaterResponse response = this.theaterService.createTheater(request);
    return WebResponse.<TheaterResponse>builder()
        .data(response)
        .build();
  }

  @PatchMapping(
      path = "/{idTheater}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<TheaterResponse> updateTheater(
      @PathVariable("idTheater") Long idTheater,
      @Valid @RequestBody UpdateTheaterRequest request){

    TheaterResponse response = this.theaterService.updateTheater(idTheater, request);
    return WebResponse.<TheaterResponse>builder()
        .data(response)
        .build();
  }

  @DeleteMapping(
      path = "/{idTheater}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<String> delete(@PathVariable("idTheater") Long idTheater) {

    theaterService.deleteTheater(idTheater);
    return WebResponse.<String>builder()
        .data("Theater deleted successfully")
        .build();
  }

  @GetMapping(
      path = "/{idTheater}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<TheaterResponse> getById(@PathVariable("idTheater") Long idTheater) {

    TheaterResponse response = theaterService.getTheaterById(idTheater);
    return WebResponse.<TheaterResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public WebResponse<List<TheaterResponse>> search(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String location,
      @RequestParam(required = false) Boolean isActive,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size
  ) {

    SearchTheaterRequest request = SearchTheaterRequest.builder()
        .name(name)
        .location(location)
        .isActive(isActive)
        .page(page)
        .size(size)
        .build();

    Page<TheaterResponse> theaters = theaterService.searchTheaters(request);

    return WebResponse.<List<TheaterResponse>>builder()
        .data(theaters.getContent())
        .paging(
            PagingResponse.builder()
                .currentPage(theaters.getNumber())
                .size(theaters.getSize())
                .totalElements(theaters.getTotalElements())
                .totalPage(theaters.getTotalPages())
                .build()
        )
        .build();
  }
}
