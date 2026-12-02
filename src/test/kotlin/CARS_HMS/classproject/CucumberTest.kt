package CARS_HMS.classproject

import org.junit.platform.suite.api.ConfigurationParameter
import org.junit.platform.suite.api.IncludeEngines
import org.junit.platform.suite.api.SelectClasspathResource
import org.junit.platform.suite.api.Suite

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("CARS_HMS/classproject/contracts")
@ConfigurationParameter(
    key = "cucumber.glue",
    value = "CARS_HMS.classproject"
)
class CucumberTest