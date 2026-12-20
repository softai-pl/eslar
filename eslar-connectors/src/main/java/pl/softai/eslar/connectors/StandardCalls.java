package pl.softai.eslar.connectors;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import pl.softai.eslar.common.AuthHeaders;
import pl.softai.eslar.common.ExchangeRequest;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.VendorCall;

final class StandardCalls {
  private StandardCalls() {}

  static VendorCall[] all() {
    return new VendorCall[] {
        new JiraCall(),
        new ConfluenceCall(),
        new ServiceNowCall(),
        new RedmineCall(),
        new ManageEngineCall(),
        new GitHubCall(),
        new GitLabCall(),
        new BitbucketCall()
    };
  }

  private static String enc(String value) {
    return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
  }

  private static String key(String key) {
    if (key == null || key.isBlank()) {
      throw new IllegalArgumentException("key is required");
    }
    return key;
  }

  static final class JiraCall implements VendorCall {
    @Override
    public String name() {
      return "jira";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/rest/api/3/issue/" + enc(key(key)),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/rest/api/3/issue",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class ConfluenceCall implements VendorCall {
    @Override
    public String name() {
      return "confluence";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/wiki/api/v2/pages/" + enc(key(key)),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/wiki/api/v2/pages",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class ServiceNowCall implements VendorCall {
    @Override
    public String name() {
      return "servicenow";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/api/now/table/incident/" + enc(key(key)),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/api/now/table/incident",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class RedmineCall implements VendorCall {
    @Override
    public String name() {
      return "redmine";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/issues/" + enc(key(key)) + ".json",
          AuthHeaders.header(target, "X-Redmine-API-Key"));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/issues.json",
          AuthHeaders.header(target, "X-Redmine-API-Key"),
          document);
    }
  }

  static final class ManageEngineCall implements VendorCall {
    @Override
    public String name() {
      return "manageengine";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/api/v3/requests/" + enc(key(key)),
          AuthHeaders.prefixed(target, "Zoho-oauthtoken "));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/api/v3/requests",
          AuthHeaders.prefixed(target, "Zoho-oauthtoken "),
          document);
    }
  }

  static final class GitHubCall implements VendorCall {
    @Override
    public String name() {
      return "github";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/repos/" + target.requireScope() + "/issues/" + enc(key(key)),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/repos/" + target.requireScope() + "/issues",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class GitLabCall implements VendorCall {
    @Override
    public String name() {
      return "gitlab";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      Map<String, String> headers = AuthHeaders.header(target, "PRIVATE-TOKEN");
      return ExchangeRequest.get(
          target.root() + "/api/v4/projects/" + target.requireScope() + "/issues/" + enc(key(key)),
          headers);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/api/v4/projects/" + target.requireScope() + "/issues",
          AuthHeaders.header(target, "PRIVATE-TOKEN"),
          document);
    }
  }

  static final class BitbucketCall implements VendorCall {
    @Override
    public String name() {
      return "bitbucket";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/2.0/repositories/" + target.requireScope() + "/pullrequests/" + enc(key(key)),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/2.0/repositories/" + target.requireScope() + "/pullrequests",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }
}
