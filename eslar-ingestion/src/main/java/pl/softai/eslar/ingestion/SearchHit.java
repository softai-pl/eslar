package pl.softai.eslar.ingestion;

final class SearchHit {
  private SearchHit() {}

  static String message(byte[] raw) {
    return JsonText.parse(raw).text("hits", "hits", 0, "_source", "message");
  }
}
