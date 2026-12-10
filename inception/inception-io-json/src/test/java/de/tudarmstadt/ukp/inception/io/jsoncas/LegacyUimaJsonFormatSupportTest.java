/*
 * Licensed to the Technische Universität Darmstadt under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The Technische Universität Darmstadt
 * licenses this file to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.tudarmstadt.ukp.inception.io.jsoncas;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Files;

import org.apache.uima.fit.factory.JCasFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.tudarmstadt.ukp.clarin.webanno.model.Project;
import de.tudarmstadt.ukp.clarin.webanno.model.SourceDocument;
import de.tudarmstadt.ukp.dkpro.core.api.metadata.type.DocumentMetaData;
import de.tudarmstadt.ukp.inception.io.jsoncas.config.LegacyUimaJsonCasFormatProperties;

class LegacyUimaJsonFormatSupportTest
{
    @Test
    void thatWriteProducesOnlyTheJsonFile(@TempDir File aTargetFolder) throws Exception
    {
        var project = Project.builder().withName("test").build();
        var document = SourceDocument.builder().withProject(project).withName("doc.txt").build();

        var jcas = JCasFactory.createText("This is a test.", "en");
        var dmd = DocumentMetaData.create(jcas);
        dmd.setDocumentId("doc.txt");

        var sut = new LegacyUimaJsonFormatSupport(new LegacyUimaJsonCasFormatProperties());

        var exportedFile = sut.write(document, jcas.getCas(), aTargetFolder, true);
        try {
            assertThat(aTargetFolder.list()) //
                    .as("writer must not leave a TypeSystem.xml next to the JSON file") //
                    .containsExactly("doc.json");
            assertThat(exportedFile.getName()).endsWith(".json");
            assertThat(Files.readString(exportedFile.toPath())).contains("This is a test.");
        }
        finally {
            exportedFile.delete();
        }
    }
}
