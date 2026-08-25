/*
 *  Licensed to GraphHopper GmbH under one or more contributor
 *  license agreements. See the NOTICE file distributed with this work for
 *  additional information regarding copyright ownership.
 *
 *  GraphHopper GmbH licenses this file to you under the Apache License,
 *  Version 2.0 (the "License"); you may not use this file except in
 *  compliance with the License. You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package com.graphhopper.routing.util;

/**
 * Profile name constants for custom bike variants. Registration is done via {@link com.graphhopper.routing.ev.DefaultImportRegistry}.
 */
public final class VehicleEncodedValuesFactory {
    public static final String CAR = "car";
    public static final String BIKE = "bike";
    public static final String RACINGBIKE = "racingbike";
    public static final String MOUNTAINBIKE = "mtb";
    public static final String FOOT = "foot";
    public static final String HIKE = "hike";
    public static final String MOTORCYCLE = "motorcycle";
    public static final String WHEELCHAIR = "wheelchair";
    public static final String IBC = "ibc";
    public static final String EAC = "eac";
    public static final String SAF = "saf";

    private VehicleEncodedValuesFactory() {
    }
}
