package pl.softai.eslar.ingestion;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.URI;

import pl.softai.eslar.common.Exchange;
import pl.softai.eslar.common.ExchangeRequest;
import pl.softai.eslar.common.VendorChannel;

/**
 * UDP channel for RFC 5424 syslog. URL form: udp://host:port
 */
public final class SyslogChannel implements VendorChannel {
  @Override
  public boolean supports(String url) {
    return url != null && url.startsWith("udp://");
  }

  @Override
  public Exchange send(ExchangeRequest request) {
    URI uri = URI.create(request.url());
    String host = uri.getHost();
    int port = uri.getPort() > 0 ? uri.getPort() : 514;
    boolean receive = !"SEND".equals(request.method());
    try (DatagramSocket socket = receive ? new DatagramSocket(port) : new DatagramSocket()) {
      socket.setSoTimeout(3000);
      if ("SEND".equals(request.method())) {
        byte[] body = request.body();
        DatagramPacket packet = new DatagramPacket(body, body.length, new InetSocketAddress(host, port));
        socket.send(packet);
        return new Exchange(200, body);
      }
      byte[] buf = new byte[8192];
      DatagramPacket packet = new DatagramPacket(buf, buf.length);
      socket.receive(packet);
      byte[] got = new byte[packet.getLength()];
      System.arraycopy(packet.getData(), packet.getOffset(), got, 0, packet.getLength());
      return new Exchange(200, got);
    } catch (Exception failed) {
      throw new IllegalStateException("syslog call failed: " + failed.getMessage(), failed);
    }
  }
}
