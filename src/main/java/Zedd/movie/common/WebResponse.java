package Zedd.movie.common;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WebResponse<T> {

  private T data;
  private PagingResponse paging;
}
