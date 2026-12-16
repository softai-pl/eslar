package pl.softai.eslar.sandbox;

final class GcpProfile implements CloudProfile {
  @Override
  public String name() {
    return "gcp";
  }

  @Override
  public String valuesFile() {
    return "deploy/helm/eslar/values-gcp.yaml";
  }
}

final class AwsProfile implements CloudProfile {
  @Override
  public String name() {
    return "aws";
  }

  @Override
  public String valuesFile() {
    return "deploy/helm/eslar/values-aws.yaml";
  }
}

final class AzureProfile implements CloudProfile {
  @Override
  public String name() {
    return "azure";
  }

  @Override
  public String valuesFile() {
    return "deploy/helm/eslar/values-azure.yaml";
  }
}
