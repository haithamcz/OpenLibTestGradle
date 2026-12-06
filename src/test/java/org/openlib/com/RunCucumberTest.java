package org.openlib.com;

import org.junit.platform.suite.api.ConfigurationParametersResource;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Runs every feature under src/test/resources/features through the Cucumber JUnit Platform engine.
 * Glue, plugins and report settings come from cucumber.properties, which the IDE's Cucumber
 * runner reads too, so both ways of running use the same configuration.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParametersResource("cucumber.properties")
public class RunCucumberTest {
}
