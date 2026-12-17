package pl.softai.eslar.connectors;

import pl.softai.eslar.common.VendorSignature;

final class JiraAdapter extends ConformingAdapter {
  JiraAdapter() {
    super("jira", VendorSignature.http(
        "GET /rest/api/3/issue/{issueIdOrKey} key https://developer.atlassian.com/cloud/jira/platform/rest/v3/intro/"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("key");
  }
}

final class ConfluenceAdapter extends ConformingAdapter {
  ConfluenceAdapter() {
    super("confluence", VendorSignature.http(
        "Confluence Cloud REST v2 page id https://developer.atlassian.com/cloud/confluence/rest/v2/intro/"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("id");
  }
}

final class ServiceNowAdapter extends ConformingAdapter {
  ServiceNowAdapter() {
    super("servicenow", VendorSignature.http(
        "GET /api/now/table/incident result.number https://www.servicenow.com/docs/api/khub/maps/MVRCUFVyKWd7vUoUukbW6g/topics/bRERdJSjwCv6ACu52tHaCw/content"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("result", "number");
  }
}

final class RedmineAdapter extends ConformingAdapter {
  RedmineAdapter() {
    super("redmine", VendorSignature.http(
        "GET /issues.json issue.id https://www.redmine.org/projects/redmine/wiki/rest_api"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("issue", "id");
  }
}

final class ManageEngineAdapter extends ConformingAdapter {
  ManageEngineAdapter() {
    super("manageengine", VendorSignature.http(
        "ServiceDesk Plus Cloud API v3 request.id https://www.manageengine.com/products/service-desk/sdpop-v3-api/"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("request", "id");
  }
}

final class GitHubAdapter extends ConformingAdapter {
  GitHubAdapter() {
    super("github", new VendorSignature(
        "REST issue number https://docs.github.com/en/rest",
        "org.kohsuke:github-api"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("number");
  }
}

final class GitLabAdapter extends ConformingAdapter {
  GitLabAdapter() {
    super("gitlab", new VendorSignature(
        "REST v4 issue iid https://docs.gitlab.com/ee/api/rest/",
        "org.gitlab4j:gitlab4j-api"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("iid");
  }
}

final class BitbucketAdapter extends ConformingAdapter {
  BitbucketAdapter() {
    super("bitbucket", VendorSignature.http(
        "REST 2.0 pull request id https://api.bitbucket.org/2.0 https://developer.atlassian.com/cloud/bitbucket/rest/v2/intro/"));
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("id");
  }
}
