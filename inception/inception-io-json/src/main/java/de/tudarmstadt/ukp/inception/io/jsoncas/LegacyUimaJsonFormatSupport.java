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

import static java.io.File.createTempFile;
import static org.apache.uima.fit.factory.AnalysisEngineFactory.createEngineDescription;
import static org.apache.uima.fit.factory.ConfigurationParameterFactory.addConfigurationParameters;

import java.io.File;
import java.io.IOException;

import org.apache.uima.UIMAException;
import org.apache.uima.analysis_engine.AnalysisEngineDescription;
import org.apache.uima.cas.CAS;
import org.apache.uima.resource.ResourceInitializationException;
import org.apache.uima.resource.metadata.TypeSystemDescription;
import org.dkpro.core.io.json.JsonWriter;

import de.tudarmstadt.ukp.clarin.webanno.api.format.UimaReaderWriterFormatSupport_ImplBase;
import de.tudarmstadt.ukp.clarin.webanno.model.Project;
import de.tudarmstadt.ukp.clarin.webanno.model.SourceDocument;
import de.tudarmstadt.ukp.inception.io.jsoncas.config.LegacyUimaJsonCasFormatProperties;

public class LegacyUimaJsonFormatSupport
    extends UimaReaderWriterFormatSupport_ImplBase
{
    public static final String ID = "json";
    public static final String NAME = "UIMA CAS JSON (legacy)";

    private final LegacyUimaJsonCasFormatProperties properties;

    public LegacyUimaJsonFormatSupport(LegacyUimaJsonCasFormatProperties aProps)
    {
        properties = aProps;
    }

    @Override
    public String getId()
    {
        return ID;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public boolean isWritable()
    {
        return true;
    }

    @Override
    public AnalysisEngineDescription getWriterDescription(Project aProject,
            TypeSystemDescription aTSD, CAS aCAS)
        throws ResourceInitializationException
    {
        return createEngineDescription(JsonWriter.class, aTSD, //
                JsonWriter.PARAM_OMIT_DEFAULT_VALUES, properties.isOmitDefaultValues());
    }

    @Override
    public File write(SourceDocument aDocument, CAS aCas, File aTargetFolder,
            boolean aStripExtension)
        throws UIMAException, IOException
    {
        // Unless an explicit type system file is configured, the JsonWriter writes a
        // TypeSystem.xml into the target folder next to the JSON file. The export expects the
        // writer to produce exactly one file, so we redirect the type system to a temporary file
        // outside the target folder and discard it afterwards.
        var typeSystemFile = createTempFile("inception-json-typesystem", ".xml");
        try {
            var writer = getWriterDescription(aDocument.getProject(), null, aCas);
            addConfigurationParameters(writer, //
                    JsonWriter.PARAM_TYPE_SYSTEM_FILE, typeSystemFile);
            return write(aDocument, aCas, aTargetFolder, aStripExtension, writer);
        }
        finally {
            typeSystemFile.delete();
        }
    }
}
