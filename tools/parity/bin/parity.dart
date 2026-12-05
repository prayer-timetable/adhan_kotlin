// Emits the golden cross-check data for the Kotlin port, as TSV.
//
//   cd tools/parity
//   dart pub get
//   dart run bin/parity.dart > ../../src/jvmTest/resources/dart-golden.tsv
//
// Each line records one case and the exact instants adhan_dart returns, so
// DartGoldenTest can re-run the same matrix in Kotlin and diff to the second.
//
// Columns (tab separated):
//   city year month day method precision
//   madhab highLatitudeRule polarCircleResolution rounding shafaq
//   adjFajr adjDhuhr adjIsha
//   fajr sunrise dhuhr asr sunset maghrib isha ishaBefore fajrAfter
//   middleOfTheNight lastThirdOfTheNight qibla
//
// Unset overrides are "-".
import 'package:adhan_dart/adhan_dart.dart';

const Map<String, List<double>> cities = {
  'dublin': [53.3498, -6.2603],
  'cork': [51.8985, -8.4756],
  'letterkenny': [54.95, -7.7342],
  'tromso': [69.6492, 18.9553],
  'oslo': [59.9139, 10.7522],
  'london': [51.5074, -0.1278],
  'edinburgh': [55.9533, -3.1883],
  'raleigh': [35.775, -78.6336],
  'newyork': [40.7128, -74.0060],
  'makkah': [21.427009, 39.828685],
  'doha': [25.283897, 51.528770],
  'dubai': [25.263056, 55.297222],
  'karachi': [24.8607, 67.0011],
  'jakarta': [-6.2088, 106.8456],
  'sydney': [-33.8688, 151.2093],
  'tehran': [35.715298, 51.404343],
  'casablanca': [33.5731, -7.5898],
  'reykjavik': [64.1466, -21.9426],
  'honolulu': [21.3069, -157.8583],
  'auckland': [-36.8485, 174.7633],
  'ushuaia': [-54.8019, -68.3030],
  'cairo': [30.0444, 31.2357],
  'beirut': [33.8938, 35.5018],
};

/// Cities used for the full method matrix (all 23 presets).
const List<String> matrixCities = [
  'dublin',
  'cork',
  'letterkenny',
  'tromso',
  'oslo',
  'london',
  'edinburgh',
  'raleigh',
  'newyork',
  'makkah',
  'doha',
  'dubai',
  'karachi',
  'jakarta',
  'sydney',
  'honolulu',
  'auckland',
];

/// Cities used for the parameter-override matrix.
const List<String> variantCities = [
  'dublin',
  'tromso',
  'oslo',
  'edinburgh',
  'makkah',
  'sydney',
  'reykjavik',
  'ushuaia',
  'auckland',
];

const List<List<int>> dates = [
  [2026, 1, 15],
  [2026, 3, 29], // EU spring forward
  [2026, 6, 21], // solstice / midnight sun
  [2026, 10, 25], // EU fall back
  [2026, 11, 27],
  [2024, 2, 29], // leap day
  [2024, 12, 21], // solstice / polar night
  [2027, 7, 1],
];

const List<List<int>> variantDates = [
  [2026, 1, 15],
  [2026, 3, 29],
  [2026, 6, 21],
  [2026, 10, 25],
  [2024, 12, 21],
];

/// Cities and dates that trigger DST boundary edge cases.
const List<List<Object>> dstCases = [
  ['cairo', 2026, 4, 23],
  ['beirut', 2026, 3, 28],
];

final Map<String, CalculationParameters Function()> methods = {
  'algerian': CalculationMethodParameters.algerian,
  'dubai': CalculationMethodParameters.dubai,
  'egyptian': CalculationMethodParameters.egyptian,
  'france': CalculationMethodParameters.france,
  'gulfRegion': CalculationMethodParameters.gulfRegion,
  'indonesian': CalculationMethodParameters.indonesian,
  'jafari': CalculationMethodParameters.jafari,
  'jordan': CalculationMethodParameters.jordan,
  'karachi': CalculationMethodParameters.karachi,
  'kuwait': CalculationMethodParameters.kuwait,
  'moonsightingCommittee':
      CalculationMethodParameters.moonsightingCommittee,
  'morocco': CalculationMethodParameters.morocco,
  'muslimWorldLeague': CalculationMethodParameters.muslimWorldLeague,
  'northAmerica': CalculationMethodParameters.northAmerica,
  'other': CalculationMethodParameters.other,
  'portugal': CalculationMethodParameters.portugal,
  'qatar': CalculationMethodParameters.qatar,
  'russia': CalculationMethodParameters.russia,
  'singapore': CalculationMethodParameters.singapore,
  'tehran': CalculationMethodParameters.tehran,
  'tunisia': CalculationMethodParameters.tunisia,
  'turkiye': CalculationMethodParameters.turkiye,
  'ummAlQura': CalculationMethodParameters.ummAlQura,
};

String seconds(DateTime value) =>
    (value.millisecondsSinceEpoch / 1000.0).toStringAsFixed(3);

void emit({
  required String city,
  required List<int> date,
  required String method,
  required bool precision,
  Madhab? madhab,
  HighLatitudeRule? highLatitudeRule,
  PolarCircleResolution? polarCircleResolution,
  Rounding? rounding,
  Shafaq? shafaq,
  Map<Prayer, int>? adjustments,
}) {
  final coords = cities[city]!;
  final parameters = methods[method]!();
  if (madhab != null) parameters.madhab = madhab;
  if (highLatitudeRule != null) parameters.highLatitudeRule = highLatitudeRule;
  if (polarCircleResolution != null) {
    parameters.polarCircleResolution = polarCircleResolution;
  }
  if (rounding != null) parameters.rounding = rounding;
  if (shafaq != null) parameters.shafaq = shafaq;
  if (adjustments != null) parameters.adjustments = adjustments;

  final coordinates = Coordinates(coords[0], coords[1]);
  final times = PrayerTimes(
    coordinates: coordinates,
    date: DateTime.utc(date[0], date[1], date[2]),
    calculationParameters: parameters,
    precision: precision,
  );
  final sunnah = SunnahTimes(times);

  final fields = <String>[
    city,
    '${date[0]}',
    '${date[1]}',
    '${date[2]}',
    method,
    precision ? '1' : '0',
    madhab?.name ?? '-',
    highLatitudeRule?.name ?? '-',
    polarCircleResolution?.name ?? '-',
    rounding?.name ?? '-',
    shafaq?.name ?? '-',
    adjustments == null ? '-' : '${adjustments[Prayer.fajr]}',
    adjustments == null ? '-' : '${adjustments[Prayer.dhuhr]}',
    adjustments == null ? '-' : '${adjustments[Prayer.isha]}',
    seconds(times.fajr),
    seconds(times.sunrise),
    seconds(times.dhuhr),
    seconds(times.asr),
    seconds(times.sunset),
    seconds(times.maghrib),
    seconds(times.isha),
    seconds(times.ishaBefore),
    seconds(times.fajrAfter),
    seconds(sunnah.middleOfTheNight),
    seconds(sunnah.lastThirdOfTheNight),
    Qibla.qibla(coordinates).toStringAsFixed(12),
  ];
  print(fields.join('\t'));
}

void main() {
  print('# adhan_dart ${DateTime.now().toUtc().toIso8601String()} golden data');

  for (final city in matrixCities) {
    for (final date in dates) {
      for (final method in methods.keys) {
        for (final precision in [true, false]) {
          emit(city: city, date: date, method: method, precision: precision);
        }
      }
    }
  }

  for (final city in variantCities) {
    for (final date in variantDates) {
      for (final precision in [true, false]) {
        for (final resolution in PolarCircleResolution.values) {
          emit(
            city: city,
            date: date,
            method: 'muslimWorldLeague',
            precision: precision,
            polarCircleResolution: resolution,
          );
        }
        for (final rule in HighLatitudeRule.values) {
          emit(
            city: city,
            date: date,
            method: 'muslimWorldLeague',
            precision: precision,
            highLatitudeRule: rule,
          );
        }
        for (final madhab in Madhab.values) {
          emit(
            city: city,
            date: date,
            method: 'muslimWorldLeague',
            precision: precision,
            madhab: madhab,
          );
        }
        for (final shafaq in Shafaq.values) {
          emit(
            city: city,
            date: date,
            method: 'moonsightingCommittee',
            precision: precision,
            shafaq: shafaq,
          );
        }
        for (final rounding in Rounding.values) {
          emit(
            city: city,
            date: date,
            method: 'muslimWorldLeague',
            precision: precision,
            rounding: rounding,
          );
        }
        emit(
          city: city,
          date: date,
          method: 'muslimWorldLeague',
          precision: precision,
          adjustments: {
            Prayer.fajr: 2,
            Prayer.dhuhr: -4,
            Prayer.isha: 5,
          },
        );
      }
    }
  }

  for (final entry in dstCases) {
    final city = entry[0] as String;
    final date = [entry[1] as int, entry[2] as int, entry[3] as int];
    for (final method in ['egyptian', 'muslimWorldLeague']) {
      for (final precision in [true, false]) {
        emit(city: city, date: date, method: method, precision: precision);
      }
    }
  }
}
