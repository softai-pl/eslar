package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;

final class BoardHandler implements ConsoleHandler {
  private final ReviewBoard board;

  BoardHandler(ReviewBoard board) {
    this.board = board;
  }

  @Override
  public String path() {
    return "/api/board";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.jsonNotes(board.notes()));
  }
}
