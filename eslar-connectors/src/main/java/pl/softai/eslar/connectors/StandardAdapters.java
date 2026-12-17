package pl.softai.eslar.connectors;

final class JiraAdapter extends ConformingAdapter {
  JiraAdapter() {
    super("jira");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("key");
  }
}

final class ConfluenceAdapter extends ConformingAdapter {
  ConfluenceAdapter() {
    super("confluence");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("id");
  }
}

final class ServiceNowAdapter extends ConformingAdapter {
  ServiceNowAdapter() {
    super("servicenow");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("result", "number");
  }
}

final class RedmineAdapter extends ConformingAdapter {
  RedmineAdapter() {
    super("redmine");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("issue", "id");
  }
}

final class ManageEngineAdapter extends ConformingAdapter {
  ManageEngineAdapter() {
    super("manageengine");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("request", "id");
  }
}

final class GitHubAdapter extends ConformingAdapter {
  GitHubAdapter() {
    super("github");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("number");
  }
}

final class GitLabAdapter extends ConformingAdapter {
  GitLabAdapter() {
    super("gitlab");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("iid");
  }
}

final class BitbucketAdapter extends ConformingAdapter {
  BitbucketAdapter() {
    super("bitbucket");
  }

  @Override
  protected String identifierOf(String document) {
    return JsonText.parse(document).text("id");
  }
}
