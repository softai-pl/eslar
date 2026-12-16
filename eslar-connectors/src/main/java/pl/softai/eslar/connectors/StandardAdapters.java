package pl.softai.eslar.connectors;

final class JiraAdapter extends UnlinkedAdapter {
  JiraAdapter() { super("jira"); }
}

final class ConfluenceAdapter extends UnlinkedAdapter {
  ConfluenceAdapter() { super("confluence"); }
}

final class ServiceNowAdapter extends UnlinkedAdapter {
  ServiceNowAdapter() { super("servicenow"); }
}

final class RedmineAdapter extends UnlinkedAdapter {
  RedmineAdapter() { super("redmine"); }
}

final class ManageEngineAdapter extends UnlinkedAdapter {
  ManageEngineAdapter() { super("manageengine"); }
}

final class GitHubAdapter extends UnlinkedAdapter {
  GitHubAdapter() { super("github"); }
}

final class GitLabAdapter extends UnlinkedAdapter {
  GitLabAdapter() { super("gitlab"); }
}

final class BitbucketAdapter extends UnlinkedAdapter {
  BitbucketAdapter() { super("bitbucket"); }
}
