/*
 * Copyright 2012-2025 CodeLibs Project and the Others.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.codelibs.opensearch.fess.index.analysis;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.Reader;
import java.io.StringReader;

import org.codelibs.opensearch.fess.service.FessAnalysisService;
import org.junit.Before;
import org.junit.Test;
import org.opensearch.Version;
import org.opensearch.cluster.metadata.IndexMetadata;
import org.opensearch.common.settings.Settings;
import org.opensearch.core.index.Index;
import org.opensearch.env.Environment;
import org.opensearch.index.IndexSettings;
import org.opensearch.index.analysis.CharFilterFactory;

public class TraditionalChineseConvertCharFilterFactoryTest {

    private IndexSettings indexSettings;
    private Environment environment;
    private FessAnalysisService fessAnalysisService;

    @Before
    public void setUp() {
        final Index index = new Index("test_index", "test_uuid");
        final Settings nodeSettings = Settings.builder().build();
        indexSettings = new IndexSettings(
            IndexMetadata.builder("test_index")
                .settings(Settings.builder()
                    .put(IndexMetadata.SETTING_VERSION_CREATED, Version.CURRENT)
                    .put(IndexMetadata.SETTING_NUMBER_OF_SHARDS, 1)
                    .put(IndexMetadata.SETTING_NUMBER_OF_REPLICAS, 0))
                .build(),
            nodeSettings
        );
        environment = mock(Environment.class);
        fessAnalysisService = mock(FessAnalysisService.class);

        when(fessAnalysisService.loadClass(anyString())).thenReturn(null);
    }

    /** Stands in for the factory of analysis-stconvert, which is not on the test class path. */
    public static class FakeConvertCharFilterFactory implements CharFilterFactory {
        static final Reader CONVERTED = new StringReader("converted");

        public FakeConvertCharFilterFactory(final IndexSettings indexSettings, final Environment env, final String name,
                final Settings settings) {
        }

        @Override
        public String name() {
            return "fake";
        }

        @Override
        public Reader create(final Reader reader) {
            return CONVERTED;
        }
    }

    @Test
    public void testDelegatesToStConvertFactory() {
        assertDelegates("com.infinilabs.stconvert.opensearch.STConvertCharFilterFactory");
    }

    @Test
    public void testDelegatesToForkedStConvertFactory() {
        assertDelegates("org.opensearch.index.analysis.STConvertCharFilterFactory");
    }

    private void assertDelegates(final String className) {
        doReturn(FakeConvertCharFilterFactory.class).when(fessAnalysisService).loadClass(className);

        final TraditionalChineseConvertCharFilterFactory factory = new TraditionalChineseConvertCharFilterFactory(indexSettings,
                environment, "test", Settings.EMPTY, fessAnalysisService);

        assertSame(FakeConvertCharFilterFactory.CONVERTED, factory.create(new StringReader("繁體中文")));
    }

    @Test
    public void testCreateReturnsOriginalReader() {
        final Settings settings = Settings.EMPTY;
        final TraditionalChineseConvertCharFilterFactory factory =
                new TraditionalChineseConvertCharFilterFactory(indexSettings, environment, "test", settings, fessAnalysisService);

        final Reader inputReader = new StringReader("简体中文");
        final Reader outputReader = factory.create(inputReader);

        assertNotNull(outputReader);
        assertSame(inputReader, outputReader);
    }

    @Test
    public void testCreateWithConvertType() {
        final Settings settings = Settings.builder()
                .put("convert_type", "s2t")
                .build();

        final TraditionalChineseConvertCharFilterFactory factory =
                new TraditionalChineseConvertCharFilterFactory(indexSettings, environment, "chinese_convert_test", settings, fessAnalysisService);

        final Reader inputReader = new StringReader("简体中文");
        final Reader outputReader = factory.create(inputReader);

        assertNotNull(outputReader);
        assertSame(inputReader, outputReader);
    }
}
